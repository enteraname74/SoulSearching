package com.github.enteraname74.soulsearching.domain.usecase

import com.github.enteraname74.soulsearching.coreui.feedbackmanager.FeedbackPopUpManager
import com.github.enteraname74.soulsearching.coreui.strings.SoulTexts
import com.github.enteraname74.soulsearching.domain.usecase.music.CommonMusicUseCase
import com.github.enteraname74.soulsearching.domain.usecase.music.RemoveLocallyOrDeleteMusicUseCase
import com.github.enteraname74.soulsearching.features.playback.manager.PlaybackManager
import com.github.enteraname74.soulsearching.util.pathExists

class CheckAndDeleteMusicsIfNotExistUseCase(
    private val commonMusicUseCase: CommonMusicUseCase,
    private val playbackManager: PlaybackManager,
    private val removeLocallyOrDeleteMusicUseCase: RemoveLocallyOrDeleteMusicUseCase,
    private val feedbackPopUpManager: FeedbackPopUpManager,
) {
    suspend operator fun invoke() {
        var deleteCount = 0
        // TODO OPTIMIZATION: Improve check?
        val all = commonMusicUseCase.getAllLocalMusic()
        for (music in all) {
            music.localPath?.let {
                if (!pathExists(it)) {
                    playbackManager.removeSongsFromPlayedList(
                        musicIds = listOf(music.musicId)
                    )
                    val hasBeenDeleted = removeLocallyOrDeleteMusicUseCase(music = music)
                    if (hasBeenDeleted) {
                        deleteCount += 1
                    }
                }
            }
        }

        if (deleteCount > 0) {
            feedbackPopUpManager.showFeedback(
                feedback = SoulTexts.deletedMusicsAutomatically(total = deleteCount)
            )
        }
    }
}