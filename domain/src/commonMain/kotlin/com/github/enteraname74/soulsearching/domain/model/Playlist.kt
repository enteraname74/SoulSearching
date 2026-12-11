package com.github.enteraname74.soulsearching.domain.model

import com.github.enteraname74.soulsearching.domain.util.DateUtils
import kotlin.math.max
import kotlin.math.min
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Represent a playlist with information related to it.
 * It does not possess its musics or its cover directly.
 */
data class Playlist(
    val playlistId: Uuid = Uuid.random(),
    val remoteId: Uuid? = null,
    val name: String = "",
    val cover: Cover? = null,
    val isFavorite: Boolean = false,
    val addedDate: Instant,
    val userUpdatedAt: Instant,
    val nbPlayed: Int = 0,
    val isInQuickAccess: Boolean = false,
    val lastUpdatedMillis: Long? = DateUtils.now(),
) {
    fun merge(
        cloudPlaylistInfo: CloudPlaylist.Info,
        mergeMode: MergeMode,
    ): Playlist {
        return when (mergeMode) {
            MergeMode.LocalFirst -> copy(
                remoteId = cloudPlaylistInfo.id,
                cover = buildNewCover(remoteCover = cloudPlaylistInfo.cover),
                addedDate = Instant.fromEpochMilliseconds(
                    min(addedDate.toEpochMilliseconds(), cloudPlaylistInfo.addedDateMillis)
                ),
                userUpdatedAt = Instant.fromEpochMilliseconds(
                    max(userUpdatedAt.toEpochMilliseconds(), cloudPlaylistInfo.userUpdatedAtMillis),
                )
            )
            MergeMode.RemoteFirst -> copy(
                remoteId = cloudPlaylistInfo.id,
                name = cloudPlaylistInfo.name,
                cover = buildNewCover(remoteCover = cloudPlaylistInfo.cover),
                isFavorite = cloudPlaylistInfo.isFavorite,
                nbPlayed = max(nbPlayed, cloudPlaylistInfo.nbPlayed),
                isInQuickAccess = cloudPlaylistInfo.isInQuickAccess,
                lastUpdatedMillis = cloudPlaylistInfo.lastUpdateAtMillis,
                addedDate = Instant.fromEpochMilliseconds(
                    min(addedDate.toEpochMilliseconds(), cloudPlaylistInfo.addedDateMillis)
                ),
                userUpdatedAt = Instant.fromEpochMilliseconds(
                    max(userUpdatedAt.toEpochMilliseconds(), cloudPlaylistInfo.userUpdatedAtMillis),
                )
            )
        }
    }

    private fun buildNewCover(
        remoteCover: RemoteCover?,
    ): Cover? =
        when {
            // If the saved cover is already an Url, we will always overwrite it with latest cloud info
            (cover is Cover.Url) || ((cover as? Cover.Grid)?.list?.all { it is Cover.Url } == true) -> remoteCover?.toCover()
            cover?.isEmpty() == false -> cover
            else -> remoteCover?.toCover()
        }
}
