package com.github.enteraname74.soulsearching.domain.model

import com.github.enteraname74.soulsearching.domain.util.DateUtils
import kotlin.math.max
import kotlin.math.min
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Represent an Album and information related to it.
 * It does not possess its musics or its cover directly.
 */
data class Album(
    val albumId: Uuid = Uuid.random(),
    val remoteId: Uuid? = null,
    val albumName: String,
    val artist: Artist,
    val cover: Cover.Simple? = null,
    val addedDate: Instant,
    val userUpdatedAt: Instant,
    val nbPlayed: Int = 0,
    val isInQuickAccess: Boolean = false,
    val lastUpdateMillis: Long? = DateUtils.now(),
    val scope: Scope = Scope.User,
) {
    override fun toString(): String =
        "Album(name: $albumName, id: $albumId, artist: $artist)"

    fun merge(
        cloudAlbum: CloudAlbum,
        artist: Artist,
        mergeMode: MergeMode,
        scope: Scope,
    ): Album =
        when (mergeMode) {
            MergeMode.LocalFirst ->
                copy(
                    remoteId = cloudAlbum.id,
                    cover = cover?.takeIf { !it.isEmpty() } ?: cloudAlbum.coverPath?.let { Cover.Url(it, null) },
                    addedDate = Instant.fromEpochMilliseconds(
                        min(addedDate.toEpochMilliseconds(), cloudAlbum.addedDateMillis)
                    ),
                    userUpdatedAt = Instant.fromEpochMilliseconds(
                        max(cloudAlbum.userUpdatedAtMillis, userUpdatedAt.toEpochMilliseconds()),
                    )
                )
            MergeMode.RemoteFirst -> copy(
                remoteId = cloudAlbum.id,
                albumName = cloudAlbum.name,
                artist = artist,
                // Prioritize local cover if possible.
                cover = cover?.takeIf { !it.isEmpty() } ?: cloudAlbum.coverPath?.let { Cover.Url(it, null) },
                nbPlayed = max(nbPlayed, cloudAlbum.nbPlayed),
                isInQuickAccess = cloudAlbum.isInQuickAccess,
                lastUpdateMillis = cloudAlbum.lastUpdateAtMillis,
                scope = scope,
                addedDate = Instant.fromEpochMilliseconds(
                    min(addedDate.toEpochMilliseconds(), cloudAlbum.addedDateMillis)
                ),
                userUpdatedAt = Instant.fromEpochMilliseconds(
                    max(cloudAlbum.userUpdatedAtMillis, userUpdatedAt.toEpochMilliseconds()),
                )
            )
        }
}
