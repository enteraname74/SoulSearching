package com.github.enteraname74.soulsearching.features.musicmanager.ext

import android.database.Cursor
import com.github.enteraname74.soulsearching.domain.model.Album
import com.github.enteraname74.soulsearching.domain.model.Artist
import com.github.enteraname74.soulsearching.domain.model.Cover
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.model.Scope
import com.github.enteraname74.soulsearching.domain.util.DateUtils
import java.io.File

private fun Cursor.getFilteredSafeString(index: Int): String =
    getString(index)?.trim().orEmpty()

fun Cursor.toMusic(): Music? =
    try {
        val albumArtist = this.getFilteredSafeString(6).takeIf { it.isNotBlank() }
        val artist = this.getFilteredSafeString(1)

        val addedDate = DateUtils.nowInstant()

        val artists: List<Artist> = buildList {
            if (albumArtist != null && albumArtist != artist) {
                add(
                    Artist(
                        artistName = albumArtist,
                        addedDate = addedDate,
                        userUpdatedAt = addedDate,
                    )
                )
            }
            add(
                Artist(
                    artistName = artist,
                    addedDate = addedDate,
                    userUpdatedAt = addedDate,
                )
            )
        }

        Music(
            name = this.getFilteredSafeString(0),
            album = Album(
                albumName = this.getFilteredSafeString(2),
                artist = artists.first(),
                addedDate = addedDate,
                userUpdatedAt = addedDate,
            ),
            artists = artists,
            duration = this.getLong(3),
            folder = File(this.getFilteredSafeString(4)).parent ?: "",
            cover = Cover.CoverFile(initialCoverPath = this.getFilteredSafeString(4)),
            albumPosition = this.getFilteredSafeString(5).toIntOrNull(),
            remoteId = null,
            localPath = this.getFilteredSafeString(4),
            remotePath = null,
            lastUpdatedMillis = null,
            scope = Scope.User,
            addedDate = addedDate,
            // A new music shares value for addedDate and userUpdatedAt fields.
            userUpdatedAt = addedDate,
        )
    } catch (e: Exception) {
        println("MusicFetcher -- Exception while fetching song on the device: $e")
        null
    }
