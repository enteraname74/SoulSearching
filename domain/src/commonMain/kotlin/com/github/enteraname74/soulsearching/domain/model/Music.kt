package com.github.enteraname74.soulsearching.domain.model

import kotlin.math.max
import kotlin.math.min
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Represent a song with information related to it.
 * It does not possess its cover directly.
 */
data class Music(
    val musicId: Uuid = Uuid.random(),
    val remoteId: String?,
    val name: String,
    val album: Album,
    val artists: List<Artist>,
    val cover: Cover.Simple,
    val albumPosition: Int?,
    val localPath: String?,
    val remotePath: String?,
    val folder: String,
    val duration: Long = 0L,
    val addedDate: Instant,
    val nbPlayed: Int = 0,
    override val isInQuickAccess: Boolean = false,
    val isHidden: Boolean = false,
    val lastUpdatedMillis: Long?,
    // Updated at field for user modification (more of edits that directly impact user important fields like name, artist,...)
    val userUpdatedAt: Instant,
    val scope: Scope,
) : QuickAccessible {
    val path: String? = localPath ?: remotePath
    val isRemoteOnly: Boolean = localPath == null && remotePath != null
    val isSynced: Boolean = localPath != null && remotePath != null
    val isLocalOnly: Boolean = localPath != null && remotePath == null

    val informationText: String = "${artists.joinToString { it.artistName }} | ${album.albumName}"

    val artistsNames: String = buildList {
        add(album.artist.artistName)
        addAll(artists.map { it.artistName })
    }.distinct().joinToString { it }

    fun hasPotentialMultipleArtists(): Boolean = artists
        .any {
            it
                .artistName
                .split(",", "&")
                .size > 1
        }

    fun merge(
        cloudMusic: CloudMusic,
        album: Album,
        artists: List<Artist>,
        mergeMode: MergeMode,
    ): Music =
        when (mergeMode) {
            MergeMode.LocalFirst -> copy(
                remoteId = cloudMusic.id,
                cover = cover.takeIf { !it.isEmpty() } ?: Cover.Url(cloudMusic.coverPath, null),
            )
            MergeMode.RemoteFirst -> copy(
                remoteId = cloudMusic.id,
                name = cloudMusic.name,
                album = album,
                artists = artists,
                remotePath = cloudMusic.path,
                albumPosition = cloudMusic.albumPosition,
                cover = cover.takeIf { !it.isEmpty() } ?: Cover.Url(cloudMusic.coverPath, null),
                lastUpdatedMillis = cloudMusic.lastUpdateAtMillis,
                nbPlayed = max(nbPlayed, cloudMusic.nbPlayed),
                isInQuickAccess = cloudMusic.isInQuickAccess,
                scope = cloudMusic.scope,
                addedDate = Instant.fromEpochMilliseconds(
                    min(addedDate.toEpochMilliseconds(), cloudMusic.addedDateMillis)
                ),
                userUpdatedAt = Instant.fromEpochMilliseconds(
                    max(userUpdatedAt.toEpochMilliseconds(), cloudMusic.userUpdatedAtMillis),
                )
            )
        }
}
