package com.github.enteraname74.localdb.migration

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.async.executeSQL

object Migration23To24 : Migration(23, 24) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.executeSQL(
            "ALTER TABLE RoomSoulSearchingSettings ADD COLUMN player_launchInitialPosition TEXT NOT NULL DEFAULT 'Expanded'"
        )
        connection.executeSQL(
            "ALTER TABLE RoomSoulSearchingSettings ADD COLUMN player_greyOutPastSongs INTEGER NOT NULL DEFAULT 0"
        )
    }
}
