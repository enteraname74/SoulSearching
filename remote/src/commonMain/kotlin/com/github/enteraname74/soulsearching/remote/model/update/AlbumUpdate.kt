package com.github.enteraname74.soulsearching.remote.model.update

import com.github.enteraname74.soulsearching.domain.model.Album
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class AlbumUpdate(
    val id: Uuid? = null,
    val name: String,
    val nbPlayed: Int,
    val isInQuickAccess: Boolean,
    val artist: ArtistUpdate,
    val addedDateMillis: Long,
    val userUpdatedAtMillis: Long,
)

fun Album.toAlbumUpdate(): AlbumUpdate =
    AlbumUpdate(
        id = remoteId,
        name = albumName,
        nbPlayed = nbPlayed,
        isInQuickAccess = isInQuickAccess,
        artist = artist.toArtistUpdate(),
        addedDateMillis = addedDate.toEpochMilliseconds(),
        userUpdatedAtMillis = userUpdatedAt.toEpochMilliseconds(),
    )
