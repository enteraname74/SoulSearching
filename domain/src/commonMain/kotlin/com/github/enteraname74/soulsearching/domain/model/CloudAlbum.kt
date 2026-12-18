package com.github.enteraname74.soulsearching.domain.model

import kotlinx.serialization.Serializable
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class CloudAlbum(
    val id: Uuid,
    val name: String,
    val coverPath: String?,
    val artist: CloudArtist,
    val nbPlayed: Int,
    val addedDateMillis: Long,
    val userUpdatedAtMillis: Long,
    val isInQuickAccess: Boolean,
    val lastUpdateAtMillis: Long,
) {
    fun toNewAlbum(
        artist: Artist,
        scope: Scope,
    ): Album =
        Album(
            albumId = Uuid.random(),
            remoteId = id,
            albumName = name,
            artist = artist,
            cover = coverPath?.let { Cover.Url(it, null) },
            addedDate = Instant.fromEpochMilliseconds(addedDateMillis),
            userUpdatedAt = Instant.fromEpochMilliseconds(userUpdatedAtMillis),
            nbPlayed = nbPlayed,
            isInQuickAccess = isInQuickAccess,
            lastUpdateMillis = lastUpdateAtMillis,
            scope = scope,
        )
}
