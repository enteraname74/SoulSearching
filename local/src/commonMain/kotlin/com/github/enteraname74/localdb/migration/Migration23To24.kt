package com.github.enteraname74.localdb.migration

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.async.executeSQL
import com.github.enteraname74.localdb.view.ROOM_ALBUM_PREVIEW_QUERY_V24
import com.github.enteraname74.localdb.view.ROOM_ARTIST_PREVIEW_QUERY_V24
import com.github.enteraname74.localdb.view.ROOM_COLLECTION_PREVIEW_QUERY_V24
import com.github.enteraname74.localdb.view.ROOM_PLAYLIST_PREVIEW_QUERY_V24

/**
 * - Adds the player_launchInitialPosition and player_greyOutPastSongs settings.
 * - Restores all time play counters that were lowered by saving stale copies of elements.
 *   A counter can't be lower than the sum of the plays recorded in the monthly listening statistics,
 *   so the highest of the two values is kept.
 * - Adds the userUpdatedAt column to musics, albums, artists, playlists and collections.
 *   Existing elements use their addedDate as the initial value.
 * - Recreates the preview views so they expose userUpdatedAt.
 * - Adds an index on RoomPlayerMusicUser.musicId.
 * - Resets the last cloud sync date so a full sync is done.
 */
object Migration23To24 : Migration(23, 24) {
    private val tablesWithPlayCounter = listOf(
        "RoomMusic" to "musicId",
        "RoomAlbum" to "albumId",
        "RoomArtist" to "artistId",
        "RoomPlaylist" to "playlistId",
        "RoomCollection" to "collectionId",
    )

    private val tablesWithUserUpdatedAt = listOf(
        "RoomMusic",
        "RoomAlbum",
        "RoomArtist",
        "RoomPlaylist",
        "RoomCollection",
    )

    private val previewViews = listOf(
        "RoomAlbumPreview" to ROOM_ALBUM_PREVIEW_QUERY_V24,
        "RoomArtistPreview" to ROOM_ARTIST_PREVIEW_QUERY_V24,
        "RoomPlaylistPreview" to ROOM_PLAYLIST_PREVIEW_QUERY_V24,
        "RoomCollectionPreview" to ROOM_COLLECTION_PREVIEW_QUERY_V24,
    )

    override suspend fun migrate(connection: SQLiteConnection) {
        // Settings
        connection.executeSQL(
            "ALTER TABLE RoomSoulSearchingSettings ADD COLUMN player_launchInitialPosition TEXT NOT NULL DEFAULT 'Expanded'"
        )
        connection.executeSQL(
            "ALTER TABLE RoomSoulSearchingSettings ADD COLUMN player_greyOutPastSongs INTEGER NOT NULL DEFAULT 0"
        )

        // Play counters
        tablesWithPlayCounter.forEach { (table, idColumn) ->
            connection.executeSQL(
                """
                    UPDATE $table
                    SET nbPlayed = (
                        SELECT SUM(stats.nbPlayed)
                        FROM RoomListeningStatistics AS stats
                        WHERE stats.$idColumn = $table.$idColumn
                    )
                    WHERE nbPlayed < (
                        SELECT COALESCE(SUM(stats.nbPlayed), 0)
                        FROM RoomListeningStatistics AS stats
                        WHERE stats.$idColumn = $table.$idColumn
                    )
                """.trimIndent()
            )
        }

        // userUpdatedAt and preview views
        previewViews.forEach { (viewName, _) ->
            connection.executeSQL("DROP VIEW IF EXISTS `$viewName`")
        }

        tablesWithUserUpdatedAt.forEach { table ->
            connection.executeSQL(
                "ALTER TABLE `$table` ADD COLUMN `userUpdatedAt` INTEGER NOT NULL DEFAULT 0"
            )
            connection.executeSQL("UPDATE `$table` SET `userUpdatedAt` = `addedDate`")
        }

        connection.executeSQL(
            "CREATE INDEX IF NOT EXISTS `index_RoomPlayerMusicUser_musicId` ON `RoomPlayerMusicUser` (`musicId`)"
        )

        // The view SQL must match exactly what Room generates, so the same queries as the @DatabaseView are used.
        previewViews.forEach { (viewName, query) ->
            connection.executeSQL("CREATE VIEW `$viewName` AS ${query.trim()}")
        }

        // Cloud
        connection.executeSQL(
            """
            UPDATE RoomCloudPreferences
            SET lastSyncMillis = NULL
            """.trimIndent()
        )
    }
}
