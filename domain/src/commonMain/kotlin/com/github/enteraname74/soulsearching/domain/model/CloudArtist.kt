package com.github.enteraname74.soulsearching.domain.model

import kotlinx.serialization.Serializable
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class CloudArtist(
    val id: Uuid,
    val name: String,
    val coverPath: String?,
    val nbPlayed: Int = 0,
    val isInQuickAccess: Boolean,
    val addedDateMillis: Long,
    val lastUpdateAtMillis: Long,
    val userUpdatedAtMillis: Long,
) {
    fun toNewArtist(
        scope: Scope,
    ): Artist =
        Artist(
            artistId = Uuid.random(),
            artistName = name,
            remoteId = id,
            cover = coverPath?.let { Cover.Url(it, null) },
            addedDate = Instant.fromEpochMilliseconds(addedDateMillis),
            nbPlayed = nbPlayed,
            isInQuickAccess = isInQuickAccess,
            lastUpdatedMillis = lastUpdateAtMillis,
            scope = scope,
            userUpdatedAt = Instant.fromEpochMilliseconds(userUpdatedAtMillis),
        )
}
