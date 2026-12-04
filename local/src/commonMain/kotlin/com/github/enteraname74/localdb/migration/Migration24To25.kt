package com.github.enteraname74.localdb.migration

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.async.executeSQL

/**
 * Restores all time play counters that were lowered by saving stale copies of elements.
 * A counter can't be lower than the sum of the plays recorded in the monthly listening statistics,
 * so the highest of the two values is kept.
 */
object Migration24To25 : Migration(24, 25) {
    private val tables = listOf(
        "RoomMusic" to "musicId",
        "RoomAlbum" to "albumId",
        "RoomArtist" to "artistId",
        "RoomPlaylist" to "playlistId",
        "RoomCollection" to "collectionId",
    )

    override suspend fun migrate(connection: SQLiteConnection) {
        tables.forEach { (table, idColumn) ->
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
    }
}
