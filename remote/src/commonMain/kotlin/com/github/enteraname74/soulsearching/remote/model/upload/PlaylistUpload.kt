package com.github.enteraname74.soulsearching.remote.model.upload

import com.github.enteraname74.soulsearching.domain.model.CoverMode
import com.github.enteraname74.soulsearching.domain.model.PlaylistWithMusics
import com.github.enteraname74.soulsearching.domain.model.toCoverMode
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class PlaylistUpload(
    val id: Uuid?,
    val name: String,
    val isFavorite: Boolean,
    val nbPlayed: Int,
    val isInQuickAccess: Boolean,
    val musicIds: List<String>,
    val addedDateMillis: Long,
    val userUpdatedAtMillis: Long,
    val coverMode: CoverMode?,
)

fun PlaylistWithMusics.toPlaylistUpload(): PlaylistUpload =
    PlaylistUpload(
        id = playlist.remoteId,
        name = playlist.name,
        isFavorite = playlist.isFavorite,
        nbPlayed = playlist.nbPlayed,
        isInQuickAccess = playlist.isInQuickAccess,
        musicIds = musics.mapNotNull { it.remoteId },
        coverMode = playlist.cover.toCoverMode(),
        addedDateMillis = playlist.addedDate.toEpochMilliseconds(),
        userUpdatedAtMillis = playlist.userUpdatedAt.toEpochMilliseconds(),
    )
