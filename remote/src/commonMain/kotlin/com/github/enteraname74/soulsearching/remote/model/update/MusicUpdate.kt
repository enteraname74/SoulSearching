package com.github.enteraname74.soulsearching.remote.model.update

import com.github.enteraname74.soulsearching.domain.model.Music
import kotlinx.serialization.Serializable

@Serializable
data class MusicUpdate(
    val id: String,
    val name: String,
    val album: AlbumUpdate,
    val artists: List<ArtistUpdate>,
    val albumPosition: Int?,
    val nbPlayed: Int,
    val isInQuickAccess: Boolean,
    val addedDateMillis: Long,
    val userUpdatedAtMillis: Long,
)

fun Music.toMusicUpdate(): MusicUpdate? =
    remoteId?.let {
        MusicUpdate(
            id = it,
            name = name,
            album = album.toAlbumUpdate(),
            artists = artists.map { it.toArtistUpdate() },
            albumPosition = albumPosition,
            nbPlayed = nbPlayed,
            isInQuickAccess = isInQuickAccess,
            addedDateMillis = addedDate.toEpochMilliseconds(),
            userUpdatedAtMillis = userUpdatedAt.toEpochMilliseconds(),
        )
    }
