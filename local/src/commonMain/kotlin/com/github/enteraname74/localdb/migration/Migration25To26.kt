package com.github.enteraname74.localdb.migration

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.async.executeSQL

/**
 * Adds the userUpdatedAt column to RoomMusic.
 * Existing musics use their addedDate as the initial value.
 */
object Migration25To26 : Migration(25, 26) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.executeSQL(
            "ALTER TABLE RoomMusic ADD COLUMN userUpdatedAt INTEGER NOT NULL DEFAULT 0"
        )
        connection.executeSQL(
            "UPDATE RoomMusic SET userUpdatedAt = addedDate"
        )
    }
}
