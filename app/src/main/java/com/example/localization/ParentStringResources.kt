package com.example.localization

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.analytics.DashboardTimeRange
import com.example.analytics.HandwritingErrorCategory
import com.example.analytics.ParentRecommendation
import com.example.analytics.RecommendationTextKey
import com.example.analytics.SkillStatus
import com.example.audio.TtsArabicStatus
import com.example.data.model.CharacterCompanion
import com.example.engine.SkillType
import com.example.game.GameType
import com.example.profile.AvatarAccessoryStyle
import com.example.profile.AvatarColorTheme
import com.example.profile.AvatarOutfitStyle
import com.example.profile.ChildAgeGroup
import com.example.profile.ChildStartingLevel
import com.example.reading.ReadingRoomId
import com.example.story.StoryReadingMode

object ParentStringResources {

    @StringRes
    fun skillTitleRes(skillType: SkillType): Int = when (skillType) {
        SkillType.VISUAL_RECOGNITION -> R.string.skill_visual_recognition
        SkillType.PHONETIC_RECOGNITION -> R.string.skill_phonetic_recognition
        SkillType.WRITING -> R.string.skill_writing
        SkillType.PRE_WRITING -> R.string.skill_pre_writing
        SkillType.SIMILAR_LETTERS_DISCRIMINATION -> R.string.skill_similar_letters
        SkillType.LETTER_FORMS -> R.string.skill_letter_forms
        SkillType.HARAKAT -> R.string.skill_harakat
        SkillType.MADD_DISCRIMINATION -> R.string.skill_madd
        SkillType.SYLLABLE_READING -> R.string.skill_syllables
        SkillType.WORD_KNOWLEDGE -> R.string.skill_word_knowledge
        SkillType.WORD_COMPREHENSION -> R.string.skill_word_comprehension
        SkillType.SENTENCE_READING -> R.string.skill_sentence_reading
        SkillType.READING_COMPREHENSION -> R.string.skill_reading_comprehension
        SkillType.LISTENING_COMPREHENSION -> R.string.skill_listening_comprehension
    }

    @StringRes
    fun skillStatusRes(status: SkillStatus): Int = when (status) {
        SkillStatus.NOT_STARTED -> R.string.status_not_started
        SkillStatus.INSUFFICIENT_DATA -> R.string.status_insufficient_data
        SkillStatus.LEARNING -> R.string.status_learning
        SkillStatus.NEEDS_REVIEW -> R.string.status_needs_review
        SkillStatus.MASTERED -> R.string.status_mastered
    }

    @StringRes
    fun handwritingErrorRes(category: HandwritingErrorCategory): Int = when (category) {
        HandwritingErrorCategory.DIRECTION -> R.string.parent_hw_err_direction
        HandwritingErrorCategory.STROKE_ORDER -> R.string.parent_hw_err_order
        HandwritingErrorCategory.INCOMPLETE_PARTS -> R.string.parent_hw_err_parts
        HandwritingErrorCategory.DOTS -> R.string.parent_hw_err_dots
        HandwritingErrorCategory.HIGH_DEVIATION -> R.string.parent_hw_err_deviation
    }

    @StringRes
    fun readingRoomRes(roomId: ReadingRoomId): Int = when (roomId) {
        ReadingRoomId.HARAKAT_ROOM -> R.string.room_harakat
        ReadingRoomId.MADD_ROOM -> R.string.room_madd
        ReadingRoomId.SYLLABLES_ROOM -> R.string.room_syllables
        ReadingRoomId.WORDS_ROOM -> R.string.room_words
        ReadingRoomId.SENTENCES_ROOM -> R.string.room_sentences
        ReadingRoomId.COMPREHENSION_ROOM -> R.string.room_comprehension
    }

    @StringRes
    fun gameTitleRes(gameType: GameType): Int = when (gameType) {
        GameType.CAR_RACING -> R.string.game_car_racing
        GameType.BALLOON_POP -> R.string.game_balloon_pop
        GameType.WORD_TRAIN -> R.string.game_word_train
        GameType.LETTER_ADVENTURE -> R.string.game_letter_adventure
        GameType.LITTLE_SUPERMARKET -> R.string.game_little_supermarket
        GameType.SPACE_ADVENTURE -> R.string.game_space_adventure
        GameType.ANIMAL_RESCUE -> R.string.game_animal_rescue
        GameType.MAGIC_MEMORY -> R.string.game_magic_memory
        GameType.LETTER_FISHING -> R.string.game_letter_fishing
        GameType.CITY_BUILDER -> R.string.game_city_builder
        GameType.ICE_CREAM_SHOP -> R.string.game_ice_cream_shop
        GameType.ROBOT_LABORATORY -> R.string.game_robot_lab
    }

    @StringRes
    fun timeRangeRes(range: DashboardTimeRange): Int = when (range) {
        DashboardTimeRange.TODAY -> R.string.parent_range_today
        DashboardTimeRange.LAST_7_DAYS -> R.string.parent_range_7d
        DashboardTimeRange.LAST_30_DAYS -> R.string.parent_range_30d
        DashboardTimeRange.ALL_TIME -> R.string.parent_range_all
    }

    @StringRes
    fun ttsStatusRes(status: TtsArabicStatus): Int = when (status) {
        TtsArabicStatus.READY_OFFLINE -> R.string.parent_tts_ready
        TtsArabicStatus.UNINITIALIZED -> R.string.parent_tts_checking
        TtsArabicStatus.READY_NETWORK_ONLY,
        TtsArabicStatus.MISSING_LANGUAGE_DATA,
        TtsArabicStatus.UNSUPPORTED,
        TtsArabicStatus.ENGINE_ERROR,
        TtsArabicStatus.DISABLED -> R.string.parent_tts_unavailable
    }

    @StringRes
    fun storyModeRes(mode: StoryReadingMode): Int = when (mode) {
        StoryReadingMode.READ_TO_ME -> R.string.parent_story_mode_read_to_me
        StoryReadingMode.READ_WITH_ME -> R.string.parent_story_mode_read_with_me
        StoryReadingMode.READ_MYSELF -> R.string.parent_story_mode_read_myself
    }

    @StringRes
    fun ageGroupRes(ageGroup: ChildAgeGroup): Int = when (ageGroup) {
        ChildAgeGroup.AGE_3_4 -> R.string.profile_age_3_4
        ChildAgeGroup.AGE_5_6 -> R.string.profile_age_5_6
        ChildAgeGroup.AGE_7_PLUS -> R.string.profile_age_7_plus
    }

    @StringRes
    fun companionNameRes(companion: CharacterCompanion): Int = when (companion) {
        CharacterCompanion.BOY -> R.string.profile_companion_boy
        CharacterCompanion.GIRL -> R.string.profile_companion_girl
        CharacterCompanion.ROBOT -> R.string.profile_companion_robot
    }

    @StringRes
    fun avatarColorRes(theme: AvatarColorTheme): Int = when (theme) {
        AvatarColorTheme.SKY_BLUE -> R.string.profile_color_sky
        AvatarColorTheme.MEADOW_GREEN -> R.string.profile_color_meadow
        AvatarColorTheme.CORAL_PINK -> R.string.profile_color_coral
        AvatarColorTheme.SUN_GOLD -> R.string.profile_color_gold
        AvatarColorTheme.ROYAL_PURPLE -> R.string.profile_color_purple
    }

    @StringRes
    fun outfitStyleRes(style: AvatarOutfitStyle): Int = when (style) {
        AvatarOutfitStyle.ADVENTURER -> R.string.profile_outfit_adventurer
        AvatarOutfitStyle.EXPLORER -> R.string.profile_outfit_explorer
        AvatarOutfitStyle.SCHOLAR -> R.string.profile_outfit_scholar
        AvatarOutfitStyle.ASTRONAUT -> R.string.profile_outfit_astronaut
    }

    @StringRes
    fun accessoryStyleRes(style: AvatarAccessoryStyle): Int = when (style) {
        AvatarAccessoryStyle.CLASSIC -> R.string.profile_acc_classic
        AvatarAccessoryStyle.STAR_CROWN -> R.string.profile_acc_crown
        AvatarAccessoryStyle.SMART_GLASSES -> R.string.profile_acc_glasses
        AvatarAccessoryStyle.HERO_CAPE -> R.string.profile_acc_cape
    }

    @StringRes
    fun startingLevelTitleRes(level: ChildStartingLevel): Int = when (level) {
        ChildStartingLevel.BEGINNER -> R.string.profile_level_beginner_title
        ChildStartingLevel.LETTERS_BASIC -> R.string.profile_level_basic_title
        ChildStartingLevel.READING_READY -> R.string.profile_level_ready_title
    }

    @StringRes
    fun startingLevelSubtitleRes(level: ChildStartingLevel): Int = when (level) {
        ChildStartingLevel.BEGINNER -> R.string.profile_level_beginner_sub
        ChildStartingLevel.LETTERS_BASIC -> R.string.profile_level_basic_sub
        ChildStartingLevel.READING_READY -> R.string.profile_level_ready_sub
    }

    @StringRes
    fun recommendationTextRes(key: RecommendationTextKey): Int = when (key) {
        RecommendationTextKey.START_FIRST_LETTERS_TITLE -> R.string.rec_start_first_letters_title
        RecommendationTextKey.START_FIRST_LETTERS_BODY -> R.string.rec_start_first_letters_body
        RecommendationTextKey.REVIEW_DUE_LETTERS_TITLE -> R.string.rec_review_due_letters_title
        RecommendationTextKey.REVIEW_DUE_LETTERS_BODY -> R.string.rec_review_due_letters_body
        RecommendationTextKey.HANDWRITING_DOTS_TITLE -> R.string.rec_hw_dots_title
        RecommendationTextKey.HANDWRITING_DOTS_BODY -> R.string.rec_hw_dots_body
        RecommendationTextKey.HANDWRITING_DIRECTION_TITLE -> R.string.rec_hw_direction_title
        RecommendationTextKey.HANDWRITING_DIRECTION_BODY -> R.string.rec_hw_direction_body
        RecommendationTextKey.CONFUSED_PAIR_PHONETIC_TITLE -> R.string.rec_confused_pair_title
        RecommendationTextKey.CONFUSED_PAIR_PHONETIC_BODY -> R.string.rec_confused_pair_body
        RecommendationTextKey.WEAK_SKILL_TITLE -> R.string.rec_weak_skill_title
        RecommendationTextKey.WEAK_SKILL_BODY -> R.string.rec_weak_skill_body
        RecommendationTextKey.NEXT_READING_ROOM_TITLE -> R.string.rec_next_room_title
        RecommendationTextKey.NEXT_READING_ROOM_BODY -> R.string.rec_next_room_body
        RecommendationTextKey.TRY_GUIDED_STORY_TITLE -> R.string.rec_try_guided_story_title
        RecommendationTextKey.TRY_GUIDED_STORY_BODY -> R.string.rec_try_guided_story_body
        RecommendationTextKey.KEEP_MOMENTUM_TITLE -> R.string.rec_keep_momentum_title
        RecommendationTextKey.KEEP_MOMENTUM_BODY -> R.string.rec_keep_momentum_body
        RecommendationTextKey.ACTION_OPEN_LETTER -> R.string.rec_action_open_letter
        RecommendationTextKey.ACTION_PRACTICE_WRITING -> R.string.rec_action_practice_writing
        RecommendationTextKey.ACTION_PRACTICE_PHONETICS -> R.string.rec_action_practice_phonetics
        RecommendationTextKey.ACTION_OPEN_READING_ROOM -> R.string.rec_action_open_reading_room
        RecommendationTextKey.ACTION_OPEN_STORIES -> R.string.rec_action_open_stories
        RecommendationTextKey.ACTION_OPEN_GAMES -> R.string.rec_action_open_games
    }

    fun formatRecommendationTitle(context: Context, rec: ParentRecommendation): String {
        val resId = recommendationTextRes(rec.titleKey)
        val args = resolveLocalizedArgs(context, rec)
        return if (args.isEmpty()) context.getString(resId) else context.getString(resId, *args.toTypedArray())
    }

    fun formatRecommendationBody(context: Context, rec: ParentRecommendation): String {
        val resId = recommendationTextRes(rec.bodyKey)
        val args = resolveLocalizedArgs(context, rec)
        return if (args.isEmpty()) context.getString(resId) else context.getString(resId, *args.toTypedArray())
    }

    private fun resolveLocalizedArgs(context: Context, rec: ParentRecommendation): List<Any> {
        return rec.formatArgs.mapIndexed { idx, raw ->
            when {
                idx == 0 && (rec.titleKey == RecommendationTextKey.WEAK_SKILL_TITLE) -> {
                    val st = runCatching { SkillType.valueOf(raw) }.getOrNull()
                    if (st != null) context.getString(skillTitleRes(st)) else raw
                }
                idx == 0 && (rec.titleKey == RecommendationTextKey.NEXT_READING_ROOM_TITLE) -> {
                    val room = ReadingRoomId.values().firstOrNull { it.id == raw }
                    if (room != null) context.getString(readingRoomRes(room)) else raw
                }
                else -> raw
            }
        }
    }
}
