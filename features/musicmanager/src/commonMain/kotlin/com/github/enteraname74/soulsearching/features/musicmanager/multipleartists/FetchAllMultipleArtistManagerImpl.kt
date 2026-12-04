package com.github.enteraname74.soulsearching.features.musicmanager.multipleartists

import com.github.enteraname74.soulsearching.domain.model.Album
import com.github.enteraname74.soulsearching.domain.model.Artist
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.util.DateUtils
import com.github.enteraname74.soulsearching.features.musicmanager.domain.OptimizedCachedData
import kotlin.uuid.Uuid

open class FetchAllMultipleArtistManagerImpl(
    private val optimizedCachedData: OptimizedCachedData
) : MultipleArtistManager() {
    override suspend fun getAlbumsOfMultipleArtist(artist: Artist): List<Album> =
        optimizedCachedData.musicsByPath.values.map { it.album }.filter {
            it.artist.artistId == artist.artistId
        }.distinctBy { it.albumId }

    override suspend fun getArtistFromName(artistName: String): Artist? =
        optimizedCachedData.musicsByPath.values
            .flatMap { it.artists }
            .distinct()
            .find { it.artistName == artistName }

    override suspend fun deleteArtists(
        artists: List<Artist>,
    ) {
        // no-op
    }

    override suspend fun getAllArtistFromName(artistsNames: List<String>): List<Artist> =
        optimizedCachedData.musicsByPath.values
            .flatMap { it.artists }
            .filter { it.artistName in artistsNames }

    override suspend fun getMusicIdsOfArtist(artist: Artist): List<Uuid> =
        optimizedCachedData.musicsByPath.values
            .filter { music -> music.artists.any { it.artistId == artist.artistId } }
            .map { it.musicId }

    override suspend fun getAlbumIdsOfArtist(artist: Artist): List<Uuid> =
        optimizedCachedData.musicsByPath
            .values
            .filter { it.album.artist.artistId == artist.artistId }
            .map { it.album.albumId }

    override suspend fun linkMusicToArtists(musicId: Uuid, artists: List<Artist>) {
        val musicEntry: Map<String, Music> = optimizedCachedData.musicsByPath
            .filter { it.value.musicId == musicId }

        val key = musicEntry.keys.firstOrNull() ?: return
        val musicToUpdate = musicEntry.values.firstOrNull() ?: return

        val updatedAt = DateUtils.nowInstant()
        optimizedCachedData.musicsByPath[key] = musicToUpdate.copy(
            artists = (musicToUpdate.artists + artists).distinctBy { it.artistId },
            userUpdatedAt = updatedAt,
        )
    }

    override suspend fun unlinkMusicsOfArtist(artist: Artist) {
        val updatedAt = DateUtils.nowInstant()
        optimizedCachedData.musicsByPath.forEach { (key, value) ->
            if (value.artists.none { it.artistId == artist.artistId }) return@forEach
            optimizedCachedData.musicsByPath[key] = value.copy(
                artists = value.artists.filter { it.artistId != artist.artistId },
                userUpdatedAt = updatedAt,
            )
        }
    }

    override suspend fun linkAlbumToArtist(
        album: Album,
        artist: Artist,
        multipleArtistName: String,
    ) {
        val updatedAt = DateUtils.nowInstant()
        val updatedAlbum = album.copy(
            artist = artist,
            userUpdatedAt = updatedAt,
        )
        val entries: Map<String, Music> = optimizedCachedData.musicsByPath
            .filter { it.value.album == album }

        entries.forEach { (key, value) ->
            optimizedCachedData.musicsByPath[key] = value.copy(
                album = updatedAlbum,
                userUpdatedAt = updatedAt,
            )
        }
    }

    override suspend fun getExistingAlbumOfFirstArtist(albumName: String, firstArtistName: String): Album? =
        optimizedCachedData.musicsByPath.values.find {
            it.album.albumName == albumName && it.album.artist.artistName == firstArtistName
        }?.album

    override suspend fun moveSongsOfAlbum(
        fromAlbum: Album,
        toAlbum: Album,
        multipleArtistName: String,
    ) {
        // We redirect the songs of the multiple artist album
        val musicsOfAlbumWithMultipleArtists =
            optimizedCachedData.musicsByPath.filter {
                it.value.album == fromAlbum
            }

        val updatedAt = DateUtils.nowInstant()
        musicsOfAlbumWithMultipleArtists.forEach { (path, music) ->
            optimizedCachedData.musicsByPath[path] = music.copy(
                album = toAlbum,
                userUpdatedAt = updatedAt,
            )
        }
    }

    override fun createNewArtist(artistName: String): Artist {
        val addedDate = DateUtils.nowInstant()
        return Artist(
            artistName = artistName,
            addedDate = addedDate,
            userUpdatedAt = addedDate,
        )
    }

    fun getPotentialMultipleArtists(): List<Artist> =
        optimizedCachedData.musicsByPath.values
            .flatMap { it.artists }
            .filter { it.isComposedOfMultipleArtists() }
            .distinctBy { it.artistId }

    fun doDataHaveMultipleArtists(): Boolean =
        getPotentialMultipleArtists().isNotEmpty()
}
