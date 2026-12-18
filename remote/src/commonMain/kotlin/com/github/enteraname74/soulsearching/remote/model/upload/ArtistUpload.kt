package com.github.enteraname74.soulsearching.remote.model.upload

import com.github.enteraname74.soulsearching.domain.model.Artist
import kotlinx.serialization.Serializable

@Serializable
data class ArtistUpload(
    val name: String,
    val nbPlayed: Int,
    val isInQuickAccess: Boolean,
    val addedDateMillis: Long,
    val userUpdatedAtMillis: Long,
)

fun Artist.toArtistUpload(): ArtistUpload =
    ArtistUpload(
        name = artistName,
        nbPlayed = nbPlayed,
        isInQuickAccess = isInQuickAccess,
        addedDateMillis = addedDate.toEpochMilliseconds(),
        userUpdatedAtMillis = userUpdatedAt.toEpochMilliseconds(),
    )
