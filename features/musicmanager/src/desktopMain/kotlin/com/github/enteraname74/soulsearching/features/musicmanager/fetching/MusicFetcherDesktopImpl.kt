package com.github.enteraname74.soulsearching.features.musicmanager.fetching

import com.github.enteraname74.soulsearching.domain.model.Album
import com.github.enteraname74.soulsearching.domain.model.Artist
import com.github.enteraname74.soulsearching.domain.model.Cover
import com.github.enteraname74.soulsearching.domain.model.Music
import com.github.enteraname74.soulsearching.domain.model.Scope
import com.github.enteraname74.soulsearching.domain.usecase.playlist.CommonPlaylistUseCase
import com.github.enteraname74.soulsearching.domain.util.AppDirectories
import com.github.enteraname74.soulsearching.domain.util.DateUtils
import org.jaudiotagger.audio.AudioFile
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import org.jaudiotagger.tag.Tag
import java.io.File
import java.net.URLConnection
import java.nio.file.Files

/**
 * Class handling music fetching for desktop application.
 */
internal class MusicFetcherDesktopImpl(
    commonPlaylistUseCase: CommonPlaylistUseCase,
) : MusicFetcher(commonPlaylistUseCase) {

    private val foldersNamesBlackList: List<String> = listOf(
        "node_modules"
    )

    private fun isMusicFile(file: File): Boolean {
        val mimeType: String = URLConnection.guessContentTypeFromName(file.name) ?: return false
        val authorizedMimeTypes =
            listOf(
                "audio/mpeg",        // MP3 files
                "audio/mp4",         // MP4 files with audio (M4A)
                "audio/wav",         // WAV files
                "audio/ogg",         // Ogg Vorbis files
                "audio/flac",        // FLAC files
                "audio/aac",         // AAC files
                "audio/opus",        // Opus files
                "audio/x-ms-wma",    // Windows Media Audio files
                "audio/aiff",        // AIFF files
                "audio/webm",        // WebM files with audio
                "audio/amr",         // AMR files
                "audio/vnd.rn-realaudio", // RealAudio files
                "audio/midi",        // MIDI files
                "audio/3gpp",        // 3GP files with audio
                "audio/x-m4a",       // M4A files
                "audio/x-xmf",       // XMF files
                "audio/x-ms-asf",    // ASF files with audio
                "audio/x-wav",       // RAW audio format (often used for WAV)
                "audio/eac3"         // Enhanced AC-3 files
            )
        return authorizedMimeTypes.contains(mimeType)
    }

    /**
     * Extract mp3 files from current directory.
     */
    private suspend fun extractMusicsFromCurrentDirectory(
        directory: File,
        updateProgress: (Float, String?) -> Unit,
        onMusicFetched: suspend (Music) -> Unit,
    ) {

        // If the folder is hidden or is in the black list, we skip it:
        if (directory.isHidden || directory.name in foldersNamesBlackList) return

        val files = directory.listFiles() ?: return

        var count = 0f
        for (file in files) {
            count += 1f
            updateProgress(count / files.size, file.parent)
            if (file.isHidden || !file.canRead() || Files.isSymbolicLink(file.toPath())) {
                continue
            } else if (isMusicFile(file = file)) {
                try {
                    val audioFile: AudioFile = AudioFileIO.read(file)
                    val tag: Tag = audioFile.tag

                    val albumArtist = tag.getFirst(FieldKey.ALBUM_ARTIST)?.takeIf { it.isNotBlank() }
                    val artist = tag.getFirst(FieldKey.ARTIST)

                    val addedDate = DateUtils.nowInstant()

                    val artists: List<Artist> = buildList {
                        if (albumArtist != null && albumArtist != artist) {
                            add(
                                Artist(
                                    artistName = albumArtist,
                                    addedDate = addedDate,
                                    userUpdatedAt = addedDate,
                                )
                            )
                        }
                        add(
                            Artist(
                                artistName = artist,
                                addedDate = addedDate,
                                userUpdatedAt = addedDate,
                            )
                        )
                    }

                    val musicToAdd = Music(
                        name = tag.getFirst(FieldKey.TITLE),
                        album = Album(
                            albumName = tag.getFirst(FieldKey.ALBUM),
                            artist = artists.first(),
                            addedDate = addedDate,
                            userUpdatedAt = addedDate,
                        ),
                        artists = artists,
                        duration = (audioFile.audioHeader.trackLength * 1_000).toLong(),
                        localPath = file.path,
                        folder = file.parent,
                        cover = Cover.CoverFile(
                            initialCoverPath = file.path,
                        ),
                        albumPosition = tag.getFirst(FieldKey.TRACK)?.toIntOrNull(),
                        scope = Scope.User,
                        remoteId = null,
                        remotePath = null,
                        lastUpdatedMillis = null,
                        addedDate = addedDate,
                        // A new music shares value for addedDate and userUpdatedAt fields.
                        userUpdatedAt = addedDate,
                    )
                    onMusicFetched(musicToAdd)
                } catch (e: Exception) {
                    println("Failed to access information about the following file: ${file.path} with error: $e")
                }
            }

            if (file.isDirectory) {
                extractMusicsFromCurrentDirectory(
                    directory = file,
                    updateProgress = updateProgress,
                    onMusicFetched = onMusicFetched,
                )
            }

        }
    }

    override suspend fun fetchMusics(
        updateProgress: (Float, String?) -> Unit,
    ) {
        val root = AppDirectories.music.toFile()
        extractMusicsFromCurrentDirectory(
            directory = root,
            updateProgress = updateProgress,
            onMusicFetched = ::cacheMusic
        )
        ensureFavoritePlaylistCreated()
    }

    override suspend fun fetchMusicsFromSelectedFolders(
        alreadyPresentMusicsPaths: List<String>,
        hiddenFoldersPaths: List<String>
    ): List<SelectableMusicItem> {
        val newMusics = ArrayList<SelectableMusicItem>()
        val alreadyPresentPaths = alreadyPresentMusicsPaths.toHashSet()
        val hiddenPaths = hiddenFoldersPaths.toHashSet()
        val root = AppDirectories.music.toFile()

        extractMusicsFromCurrentDirectory(
            directory = root,
            updateProgress = { _, _ -> },
            onMusicFetched = { music ->
                if (music.localPath !in alreadyPresentPaths && music.folder !in hiddenPaths) {
                    newMusics.add(
                        SelectableMusicItem(
                            music = music,
                            isSelected = true,
                        )
                    )
                }
            }
        )

        return newMusics
    }
}
