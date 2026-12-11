package com.github.enteraname74.localdb.view

import androidx.room3.DatabaseView
import com.github.enteraname74.soulsearching.domain.model.AlbumPreview
import com.github.enteraname74.soulsearching.domain.model.Cover
import com.github.enteraname74.soulsearching.domain.model.statistics.ListeningStatistics
import com.github.enteraname74.soulsearching.domain.util.DateUtils
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal const val ROOM_ALBUM_PREVIEW_QUERY_V24 = """
        SELECT 
        album.albumId AS id, 
        album.remoteId, 
        album.albumName AS name, 
        album.nbPlayed, 
        album.addedDate, 
        album.userUpdatedAt, 
        album.artistId,
        album.cover_url AS coverUrl, 
        (SELECT artistName FROM RoomArtist WHERE artistId = album.artistId) AS artist, 
        (
            CASE WHEN album.cover_fileCoverId IS NULL THEN 
                (
                    SELECT music.cover_fileCoverId FROM RoomMusic AS music 
                    WHERE music.albumId = album.albumId AND music.isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY 
                    CASE WHEN music.albumPosition IS NULL THEN 1 ELSE 0 END, 
                    music.albumPosition, 
                    CASE WHEN music.cover_fileCoverId IS NULL THEN 1 ELSE 0 END, 
                    music.name 
                )
            ELSE album.cover_fileCoverId END
        ) AS coverId,
        (
            SELECT music.localPath FROM RoomMusic AS music 
            WHERE music.albumId = album.albumId AND music.isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY 
            CASE WHEN music.albumPosition IS NULL THEN 1 ELSE 0 END, 
            music.albumPosition, 
            music.name 
            LIMIT 1 
        ) AS musicCoverPath,
        (
            SELECT music.cover_url FROM RoomMusic AS music 
            WHERE music.albumId = album.albumId AND music.isHidden = 0 AND scope != 'SharedPlayedList' ORDER BY 
            CASE WHEN music.albumPosition IS NULL THEN 1 ELSE 0 END, 
            music.albumPosition, 
            music.name 
            LIMIT 1 
        ) AS musicCoverUrl,
        album.isInQuickAccess 
        FROM RoomAlbum AS album 
        WHERE album.scope != 'SharedPlayedList'
    """

@DatabaseView(ROOM_ALBUM_PREVIEW_QUERY_V24)
data class RoomAlbumPreview(
    val id: Uuid,
    val remoteId: Uuid?,
    val nbPlayed: Int,
    val addedDate: Instant,
    val userUpdatedAt: Instant,
    val name: String,
    val artist: String,
    val artistId: Uuid,
    val coverId: Uuid?,
    val coverUrl: String?,
    val musicCoverUrl: String?,
    val musicCoverPath: String?,
    val isInQuickAccess: Boolean,
) {
    fun toAlbumPreview(): AlbumPreview {
        val localCover = Cover.CoverFile(
            initialCoverPath = musicCoverPath,
            fileCoverId = coverId,
        )

        val usedCover: Cover.Simple? = when {
            coverId != null -> localCover
            coverUrl != null -> {
                val fallback = if (localCover.isEmpty() && musicCoverUrl != null) {
                    Cover.Url(musicCoverUrl, localCover)
                } else {
                    localCover
                }

                Cover.Url(coverUrl, fallback)
            }
            musicCoverPath != null -> localCover
            musicCoverUrl != null -> Cover.Url(musicCoverUrl, localCover)
            else -> null
        }

        return AlbumPreview(
            id = id,
            name = name,
            artist = artist,
            cover = usedCover,
            nbPlayed = nbPlayed,
            isInQuickAccess = isInQuickAccess,
            remoteId = remoteId,
        )
    }

    fun toAlbumStats(): ListeningStatistics.AlbumStats {
        val localMonthYear = DateUtils.currentMonthYear()

        return ListeningStatistics.AlbumStats(
            album = toAlbumPreview(),
            nbPlayed = nbPlayed,
            // Dummy values, not used here
            id = "$localMonthYear-$id",
            localMonthYear = localMonthYear,
            lastUpdatedMillis = DateUtils.now(),
        )
    }
}
