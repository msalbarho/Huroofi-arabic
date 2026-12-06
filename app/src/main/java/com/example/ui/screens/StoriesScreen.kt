package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.audio.ActiveAudioState
import com.example.audio.TtsArabicStatus
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.engine.ActivityType
import com.example.engine.SkillType
import com.example.story.ArabicStoryCatalog
import com.example.story.StoryBookSpec
import com.example.story.StoryProgressState
import com.example.story.StoryReadingMode
import com.example.ui.screens.stories.StoryLibraryScreen
import com.example.ui.screens.stories.StoryReaderScreen
import com.example.ui.theme.LocalReduceMotion

@Composable
fun StoriesScreen(
    stars: Int,
    onNavigateBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onRecordStoryQuizAttempt: (
        attemptId: String,
        storyId: String,
        isCorrect: Boolean,
        claimKey: String?
    ) -> Unit,
    onStopAudio: () -> Unit = {},
    modifier: Modifier = Modifier,
    startInLibrary: Boolean = false,
    initialStoryId: String? = null,
    storyProgress: StoryProgressState = StoryProgressState(),
    lettersProgress: List<LetterProgressEntity> = emptyList(),
    skillProgress: List<SkillProgressEntity> = emptyList(),
    ttsArabicStatus: TtsArabicStatus = TtsArabicStatus.READY_OFFLINE,
    onPlayClip: (String, String?) -> Unit = { _, text -> if (text != null) onSpeak(text) },
    onSaveStoryPage: (storyId: String, pageIndex: Int) -> Unit = { _, _ -> },
    onSetReadingMode: (storyId: String, mode: StoryReadingMode) -> Unit = { _, _ -> },
    onToggleFavorite: (storyId: String) -> Unit = {},
    onWordTapped: (storyId: String, word: String, countsAsHint: Boolean) -> Unit = { _, _, _ -> },
    onRecordStoryQuestionAttempt: ((
        attemptId: String,
        storyId: String,
        questionId: String,
        skillType: SkillType,
        activityType: ActivityType,
        isCorrect: Boolean,
        usedHint: Boolean,
        linkedLetterChar: String?,
        claimKey: String?,
        starsToAward: Int
    ) -> Unit)? = null,
    onCompleteStory: (
        story: StoryBookSpec,
        correctQuestionsCount: Int,
        totalQuestionsCount: Int,
        modeUsed: StoryReadingMode,
        hintsUsedInSession: Int
    ) -> Unit = { _, _, _, _, _ -> },
    activeAudioState: ActiveAudioState = ActiveAudioState(),
    onPauseAudio: () -> Unit = {},
    onResumeAudio: () -> Unit = {}
) {
    val reduceMotion = LocalReduceMotion.current

    var activeStoryId by rememberSaveable(initialStoryId, startInLibrary) {
        mutableStateOf(
            initialStoryId ?: if (startInLibrary) null else ArabicStoryCatalog.allStories.first().id
        )
    }
    var pendingSuggestedMode by remember(activeStoryId) {
        mutableStateOf<StoryReadingMode?>(null)
    }

    AnimatedContent(
        targetState = activeStoryId,
        transitionSpec = {
            if (reduceMotion) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                fadeIn() togetherWith fadeOut()
            }
        },
        modifier = modifier,
        label = "stories_hub_reader_transition"
    ) { targetStoryId ->
        if (targetStoryId == null) {
            StoryLibraryScreen(
                stars = stars,
                storyProgress = storyProgress,
                lettersProgress = lettersProgress,
                skillProgress = skillProgress,
                onNavigateBack = onNavigateBack,
                onOpenStory = { story, suggestedMode ->
                    pendingSuggestedMode = suggestedMode
                    activeStoryId = story.id
                },
                onPlayClip = onPlayClip,
                onToggleFavorite = onToggleFavorite
            )
        } else {
            val story = ArabicStoryCatalog.findStory(targetStoryId)
                ?: ArabicStoryCatalog.allStories.first()
            val savedPage = (storyProgress.lastPageByStory[story.id] ?: 0)
                .coerceIn(0, story.pages.lastIndex.coerceAtLeast(0))
            val resolvedMode = pendingSuggestedMode
                ?: storyProgress.readingModeByStory[story.id]
                ?: StoryReadingMode.READ_TO_ME

            StoryReaderScreen(
                story = story,
                initialPageIndex = savedPage,
                initialReadingMode = resolvedMode,
                isFavorite = story.id in storyProgress.favoriteStoryIds,
                stars = stars,
                ttsArabicStatus = ttsArabicStatus,
                canReturnToLibrary = startInLibrary,
                onBackToLibrary = {
                    pendingSuggestedMode = null
                    activeStoryId = null
                },
                onNavigateBack = onNavigateBack,
                onToggleFavorite = onToggleFavorite,
                onReadingModeChanged = onSetReadingMode,
                onPageChanged = onSaveStoryPage,
                onWordTapped = onWordTapped,
                onPlayClip = onPlayClip,
                onSpeakText = onSpeak,
                onStopAudio = onStopAudio,
                onRecordQuestionAttempt = { attemptId, storyId, questionId, skillType, activityType, isCorrect, usedHint, linkedLetterChar, claimKey, starsToAward ->
                    if (onRecordStoryQuestionAttempt != null) {
                        onRecordStoryQuestionAttempt(
                            attemptId,
                            storyId,
                            questionId,
                            skillType,
                            activityType,
                            isCorrect,
                            usedHint,
                            linkedLetterChar,
                            claimKey,
                            starsToAward
                        )
                    } else {
                        onRecordStoryQuizAttempt(attemptId, storyId, isCorrect, claimKey)
                    }
                },
                onCompleteStory = onCompleteStory,
                activeAudioState = activeAudioState,
                onPauseAudio = onPauseAudio,
                onResumeAudio = onResumeAudio
            )
        }
    }
}
