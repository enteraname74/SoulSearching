package com.github.enteraname74.soulsearching.features.musicmanager.multipleartists

import com.github.enteraname74.soulsearching.domain.model.Album
import com.github.enteraname74.soulsearching.domain.model.Artist
import com.github.enteraname74.soulsearching.domain.model.MusicArtist
import com.github.enteraname74.soulsearching.domain.usecase.album.CommonAlbumUseCase
import com.github.enteraname74.soulsearching.domain.usecase.album.DeleteAlbumUseCase
import com.github.enteraname74.soulsearching.domain.usecase.album.GetCorrespondingAlbumUseCase
import com.github.enteraname74.soulsearching.domain.usecase.artist.CommonArtistUseCase
import com.github.enteraname74.soulsearching.domain.usecase.music.CommonMusicUseCase
import com.github.enteraname74.soulsearching.domain.usecase.musicartist.CommonMusicArtistUseCase
import com.github.enteraname74.soulsearching.domain.util.DateUtils
import kotlinx.coroutines.flow.firstOrNull
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.uuid.Uuid

class RepositoryMultipleArtistManagerImpl : MultipleArtistManager(), KoinComponent {
    private val commonMusicUseCase: CommonMusicUseCase by inject()
    private val commonAlbumUseCase: CommonAlbumUseCase by inject()
    private val commonArtistUseCase: CommonArtistUseCase by inject()
    private val commonMusicArtistUseCase: CommonMusicArtistUseCase by inject()
    private val getCorrespondingAlbumUseCase: GetCorrespondingAlbumUseCase by inject()
    private val deleteAlbumUseCase: DeleteAlbumUseCase by inject()

    private val cachedArtists: ArrayList<Artist> = arrayListOf()
    private val cachedMusicArtists: ArrayList<MusicArtist> = arrayListOf()
    private val cachedAlbums: ArrayList<Album> = arrayListOf()

    override suspend fun getAlbumsOfMultipleArtist(artist: Artist): List<Album> =
        commonAlbumUseCase.getAlbumsOfArtist(artistId = artist.artistId).firstOrNull() ?: emptyList()

    override suspend fun getAllArtistFromName(artistsNames: List<String>): List<Artist> =
        commonArtistUseCase.getAllFromName(artistsNames)

    override suspend fun deleteArtists(
        artists: List<Artist>,
    ) {
        // no-op, deleting artists will be done at the very end
    }

    override fun createNewArtist(artistName: String): Artist {
        val addedDate = DateUtils.nowInstant()
        val newArtist = Artist(
            artistName = artistName,
            addedDate = addedDate,
            userUpdatedAt = addedDate,
        )
        cachedArtists.add(newArtist)
        return newArtist
    }

    override suspend fun getArtistFromName(artistName: String): Artist? =
        cachedArtists.find { it.artistName == artistName }

    override suspend fun getMusicIdsOfArtist(artist: Artist): List<Uuid> =
        commonArtistUseCase.getArtistWithMusic(artistId = artist.artistId)
            .firstOrNull()
            ?.musics
            ?.map { it.musicId }
            ?: emptyList()

    override suspend fun getAlbumIdsOfArtist(artist: Artist): List<Uuid> =
        commonAlbumUseCase.getAlbumsOfArtist(artistId = artist.artistId)
            .firstOrNull()
            ?.map { it.albumId }
            ?: emptyList()

    override suspend fun linkMusicToArtists(musicId: Uuid, artists: List<Artist>) {
        cachedMusicArtists.addAll(
            artists.map { artist ->
                MusicArtist(
                    musicId = musicId,
                    artistId = artist.artistId,
                )
            }
        )
    }

    override suspend fun unlinkMusicsOfArtist(artist: Artist) {
        commonMusicArtistUseCase.deleteOfArtist(artistId = artist.artistId)
    }

    override suspend fun linkAlbumToArtist(
        album: Album,
        artist: Artist,
        multipleArtistName: String,
    ) {
        cachedAlbums.add(
            album.copy(
                artist = artist,
                userUpdatedAt = DateUtils.nowInstant(),
            )
        )
    }

    override suspend fun getExistingAlbumOfFirstArtist(albumName: String, firstArtistName: String): Album? =
        getCorrespondingAlbumUseCase(
            albumName = albumName,
            artistName = firstArtistName,
        )

    override suspend fun moveSongsOfAlbum(fromAlbum: Album, toAlbum: Album, multipleArtistName: String) {
        commonMusicUseCase.updateMusicsAlbum(
            newAlbumId = toAlbum.albumId,
            legacyAlbumId = fromAlbum.albumId,
        )
        deleteAlbumUseCase.onlyAlbum(albumId = fromAlbum.albumId)
    }

    suspend fun getPotentialMultipleArtists(): List<Artist> =
        commonArtistUseCase.getPotentialMultipleArtists()

    override suspend fun handleMultipleArtists(artistsToDivide: List<Artist>) {
        super.handleMultipleArtists(artistsToDivide)

        commonArtistUseCase.upsertAll(cachedArtists)
        commonMusicArtistUseCase.upsertAll(cachedMusicArtists)
        commonAlbumUseCase.upsertAll(cachedAlbums)

        commonArtistUseCase.deleteAll(artistsIds = artistsToDivide.map { it.artistId })
    }
}
