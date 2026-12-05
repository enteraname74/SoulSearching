package com.github.enteraname74.localdb.migration

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.async.executeSQL
import com.github.enteraname74.localdb.view.ROOM_ALBUM_PREVIEW_QUERY_V26
import com.github.enteraname74.localdb.view.ROOM_ARTIST_PREVIEW_QUERY_V26
import com.github.enteraname74.localdb.view.ROOM_COLLECTION_PREVIEW_QUERY_V26
import com.github.enteraname74.localdb.view.ROOM_PLAYLIST_PREVIEW_QUERY_V26

/**
 * - Adds the userUpdatedAt column to musics, albums, artists, playlists and collections.
 *   Existing elements use their addedDate as the initial value.
 * - Recreates the preview views so they expose userUpdatedAt.
 * - Adds an index on RoomPlayerMusicUser.musicId.
 */
object Migration25To26 : Migration(25, 26) {
    private val tablesWithUserUpdatedAt = listOf(
        "RoomMusic",
        "RoomAlbum",
        "RoomArtist",
        "RoomPlaylist",
        "RoomCollection",
    )

    private val previewViews = listOf(
        "RoomAlbumPreview" to ROOM_ALBUM_PREVIEW_QUERY_V26,
        "RoomArtistPreview" to ROOM_ARTIST_PREVIEW_QUERY_V26,
        "RoomPlaylistPreview" to ROOM_PLAYLIST_PREVIEW_QUERY_V26,
        "RoomCollectionPreview" to ROOM_COLLECTION_PREVIEW_QUERY_V26,
    )

    override suspend fun migrate(connection: SQLiteConnection) {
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

        connection.executeSQL(
            """
            UPDATE RoomCloudPreferences
            SET lastSyncMillis = NULL
            """.trimIndent()
        )
    }
}
