package com.github.enteraname74.localdb.view

import androidx.room3.DatabaseView
import com.github.enteraname74.soulsearching.domain.model.ArtistPreview
import com.github.enteraname74.soulsearching.domain.model.Cover
import com.github.enteraname74.soulsearching.domain.model.Cover.CoverFile.DevicePathSpec
import com.github.enteraname74.soulsearching.domain.model.statistics.ListeningStatistics
import com.github.enteraname74.soulsearching.domain.util.DateUtils
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal const val ROOM_ARTIST_PREVIEW_QUERY_V24 = """
        SELECT 
        artist.artistId AS id, 
        artist.remoteId,
        artist.artistName AS name, 
        artist.cover_devicePathSpecKey AS coverFolderKey,
        artist.addedDate, 
        artist.userUpdatedAt, 
        artist.nbPlayed, 
        artist.cover_url AS coverUrl, 
        (SELECT COUNT(*) FROM RoomMusicArtist AS musicArtist WHERE musicArtist.artistId = artist.artistId) AS totalMusics, 
        (
            CASE WHEN artist.cover_fileCoverId IS NULL THEN 
                (
                    SELECT music.cover_fileCoverId FROM RoomMusic AS music 
                    INNER JOIN RoomMusicArtist AS musicArtist 
                    ON music.musicId = musicArtist.musicId 
                    AND artist.artistId = musicArtist.artistId 
                    AND music.isHidden = 0 
                    AND scope != 'SharedPlayedList' 
                    AND music.cover_fileCoverId IS NOT NULL 
                    ORDER BY name ASC 
                    LIMIT 1
                )
            ELSE artist.cover_fileCoverId END
        ) AS coverId,
        (
            SELECT music.localPath FROM RoomMusic AS music 
            INNER JOIN RoomMusicArtist AS musicArtist 
            ON music.musicId = musicArtist.musicId 
            AND artist.artistId = musicArtist.artistId 
            AND music.isHidden = 0 
            AND scope != 'SharedPlayedList' 
            ORDER BY name ASC 
            LIMIT 1
        ) AS musicCoverPath,
        (
            SELECT music.cover_url FROM RoomMusic AS music 
            INNER JOIN RoomMusicArtist AS musicArtist 
            ON music.musicId = musicArtist.musicId 
            AND artist.artistId = musicArtist.artistId 
            AND music.isHidden = 0 
            AND scope != 'SharedPlayedList' 
            ORDER BY name ASC 
            LIMIT 1
        ) AS musicCoverUrl,
        artist.isInQuickAccess 
        FROM RoomArtist AS artist 
        WHERE artist.scope != 'SharedPlayedList'
    """

@DatabaseView(ROOM_ARTIST_PREVIEW_QUERY_V24)
data class RoomArtistPreview(
    val id: Uuid,
    val remoteId: Uuid?,
    val name: String,
    val addedDate: Instant,
    val userUpdatedAt: Instant,
    val nbPlayed: Int,
    val totalMusics: Int,
    val coverId: Uuid?,
    val coverUrl: String?,
    val musicCoverUrl: String?,
    val coverFolderKey: String?,
    val musicCoverPath: String?,
    val isInQuickAccess: Boolean,
) {
    fun toArtistPreview(): ArtistPreview {
        val localCover = Cover.CoverFile(
            initialCoverPath = musicCoverPath,
            fileCoverId = coverId,
            devicePathSpec = coverFolderKey?.let { key ->
                DevicePathSpec(
                    settingsKey = key,
                    dynamicElementName = name,
                    fallback = Cover.CoverFile(fileCoverId = coverId),
                )
            },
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

        return ArtistPreview(
            id = id,
            name = name,
            nbPlayed = nbPlayed,
            totalMusics = totalMusics,
            cover = usedCover,
            isInQuickAccess = isInQuickAccess,
            remoteId = remoteId,
        )
    }

    fun toArtistStats(): ListeningStatistics.ArtistStats {
        val localMonthYear = DateUtils.currentMonthYear()

        return ListeningStatistics.ArtistStats(
            artist = toArtistPreview(),
            nbPlayed = nbPlayed,
            // Dummy values, not used here
            id = "$localMonthYear-$id",
            localMonthYear = localMonthYear,
            lastUpdatedMillis = DateUtils.now(),
        )
    }
}
