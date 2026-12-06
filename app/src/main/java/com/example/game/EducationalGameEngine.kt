package com.example.game

import com.example.data.local.GameRecordEntity
import com.example.data.local.LearningAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.engine.LearningEngine
import com.example.engine.SkillType
import java.util.UUID
import kotlin.random.Random

data class AnswerSubmissionOutcome(
    val updatedState: GameSessionState,
    val attemptRecords: List<GameAttemptRecord>,
    val challengeCompletedNow: Boolean,
    val wasFirstAttempt: Boolean
)

object EducationalGameEngine {

    fun createSession(
        gameType: GameType,
        lettersProgress: List<LetterProgressEntity> = emptyList(),
        skillProgress: List<SkillProgressEntity> = emptyList(),
        recentAttempts: List<LearningAttemptEntity> = emptyList(),
        recentGames: List<GameRecordEntity> = emptyList(),
        challengeCount: Int = 6,
        forcedDifficulty: GameDifficulty? = null,
        environmentId: String = RacingEnvironment.MEADOW.id,
        sessionId: String = UUID.randomUUID().toString(),
        random: Random = Random.Default,
        nowMillis: Long = System.currentTimeMillis(),
        unlockedStoryVocabIds: Set<String> = emptySet()
    ): GameSessionState {
        val safeCount = challengeCount.coerceIn(5, 10)
        val snapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = lettersProgress,
            skillProgress = skillProgress,
            recentAttempts = recentAttempts,
            forcedDifficulty = forcedDifficulty,
            nowMillis = nowMillis,
            unlockedStoryVocabIds = unlockedStoryVocabIds
        )
        val challenges = AdaptiveChallengeGenerator.generateChallenges(
            gameType = gameType,
            snapshot = snapshot,
            count = safeCount,
            sessionId = sessionId,
            random = random
        )
        return GameSessionState(
            sessionId = sessionId,
            gameType = gameType,
            difficulty = snapshot.difficulty,
            environmentId = environmentId,
            challenges = challenges,
            currentChallengeIndex = 0,
            pauseState = GamePauseState.RUNNING,
            startedAtMillis = nowMillis
        )
    }

    fun pauseSession(state: GameSessionState): GameSessionState {
        if (state.pauseState == GamePauseState.COMPLETED) return state
        return state.copy(pauseState = GamePauseState.PAUSED)
    }

    fun resumeSession(state: GameSessionState): GameSessionState {
        if (state.pauseState == GamePauseState.COMPLETED) return state
        return state.copy(pauseState = GamePauseState.RUNNING)
    }

    fun requestHint(state: GameSessionState, fullHint: Boolean = false): GameSessionState {
        if (state.isCompleted) return state
        val nextLevel = maxOf(state.currentChallengeHintLevel, if (fullHint) 2 else 1)
        return state.copy(
            hintsUsedCount = state.hintsUsedCount + 1,
            currentChallengeHintLevel = nextLevel
        )
    }

    fun submitAnswer(
        state: GameSessionState,
        isCorrect: Boolean,
        confusedChar: String? = null
    ): AnswerSubmissionOutcome {
        val challenge = state.currentChallenge ?: return AnswerSubmissionOutcome(
            updatedState = state,
            attemptRecords = emptyList(),
            challengeCompletedNow = false,
            wasFirstAttempt = false
        )
        if (state.isCompleted) {
            return AnswerSubmissionOutcome(state, emptyList(), false, false)
        }

        val idx = state.currentChallengeIndex
        val primaryKey = "primary_$idx"
        val solvedKey = "solved_$idx"
        val isFirstAttempt = primaryKey !in state.recordedChallengeKeys
        val alreadySolved = solvedKey in state.recordedChallengeKeys

        if (alreadySolved) {
            return AnswerSubmissionOutcome(state, emptyList(), false, false)
        }

        val recordsToEmit = mutableListOf<GameAttemptRecord>()
        val nextRecordedKeys = state.recordedChallengeKeys.toMutableSet()

        if (isFirstAttempt) {
            nextRecordedKeys.add(primaryKey)
            recordsToEmit.add(
                GameAttemptRecord(
                    attemptId = "${state.sessionId}_c${idx}_first",
                    targetId = challenge.target.targetId,
                    skillType = challenge.target.skillType,
                    activityType = state.gameType.activityType,
                    isCorrect = isCorrect,
                    assistanceLevel = state.currentChallengeHintLevel,
                    linkedLetterChar = challenge.target.linkedLetterChar
                )
            )
            val baseChar = challenge.target.linkedLetterChar ?: challenge.target.targetId
            if (!isCorrect && confusedChar != null && confusedChar in LearningEngine.getSimilarLettersFor(baseChar)) {
                recordsToEmit.add(
                    GameAttemptRecord(
                        attemptId = "${state.sessionId}_c${idx}_sim",
                        targetId = baseChar,
                        skillType = SkillType.SIMILAR_LETTERS_DISCRIMINATION,
                        activityType = state.gameType.activityType,
                        isCorrect = false,
                        assistanceLevel = state.currentChallengeHintLevel,
                        linkedLetterChar = baseChar
                    )
                )
            }
        }

        val nextState = if (isCorrect) {
            nextRecordedKeys.add(solvedKey)
            val isIndependentFirstTry = isFirstAttempt && !state.currentChallengeHadMistake && state.currentChallengeHintLevel < 2
            val points = when {
                isIndependentFirstTry && state.currentChallengeHintLevel == 0 -> 25
                isFirstAttempt && state.currentChallengeHintLevel == 1 -> 15
                else -> 10
            }
            state.copy(
                score = state.score + points,
                firstTryCorrectCount = state.firstTryCorrectCount + if (isIndependentFirstTry) 1 else 0,
                correctCount = state.correctCount + 1,
                recordedChallengeKeys = nextRecordedKeys
            )
        } else {
            state.copy(
                wrongAttemptsCount = state.wrongAttemptsCount + 1,
                currentChallengeHadMistake = true,
                recordedChallengeKeys = nextRecordedKeys
            )
        }

        return AnswerSubmissionOutcome(
            updatedState = nextState,
            attemptRecords = recordsToEmit,
            challengeCompletedNow = isCorrect,
            wasFirstAttempt = isFirstAttempt
        )
    }

    fun advanceChallenge(state: GameSessionState): GameSessionState {
        val nextIndex = (state.currentChallengeIndex + 1).coerceAtMost(state.challenges.size)
        val completed = nextIndex >= state.challenges.size
        return state.copy(
            currentChallengeIndex = nextIndex,
            currentChallengeHadMistake = false,
            currentChallengeHintLevel = 0,
            pauseState = if (completed) GamePauseState.COMPLETED else state.pauseState,
            gameSpecificProgress = emptyMap()
        )
    }

    fun completeSession(
        state: GameSessionState,
        currentTotalStars: Int = 0,
        masteredLettersCount: Int = 0
    ): Pair<GameSessionState, GameResult> {
        val claimKey = "game_session_${state.gameType.name}_${state.sessionId}"
        if (state.rewardClaimed) {
            val existingResult = GameResult(
                sessionId = state.sessionId,
                gameType = state.gameType,
                score = state.score,
                totalChallenges = state.challenges.size,
                firstTryCorrectCount = state.firstTryCorrectCount,
                correctCount = state.correctCount,
                wrongAttemptsCount = state.wrongAttemptsCount,
                hintsUsedCount = state.hintsUsedCount,
                earnedStars = 0,
                claimKey = claimKey,
                rewardEvent = GameRewardEvent(
                    rewardKey = claimKey,
                    starsEarned = 0,
                    coinsEarned = 0,
                    unlockedCosmetics = emptyList(),
                    alreadyClaimed = true
                )
            )
            return state.copy(pauseState = GamePauseState.COMPLETED) to existingResult
        }

        val earnedStars = calculateEarnedStars(
            firstTryCorrect = state.firstTryCorrectCount,
            correctTotal = state.correctCount,
            hintsUsed = state.hintsUsedCount
        )
        val coinsEarned = if (earnedStars > 0) (earnedStars / 2).coerceAtLeast(1) else 0

        val previousUnlocks = unlockedCosmeticIds(currentTotalStars, masteredLettersCount)
        val updatedUnlocks = unlockedCosmeticsFor(currentTotalStars + earnedStars, masteredLettersCount)
        val newlyUnlocked = updatedUnlocks.filter { it.id !in previousUnlocks }

        val updatedState = state.copy(
            rewardClaimed = true,
            pauseState = GamePauseState.COMPLETED
        )

        val result = GameResult(
            sessionId = state.sessionId,
            gameType = state.gameType,
            score = state.score,
            totalChallenges = state.challenges.size,
            firstTryCorrectCount = state.firstTryCorrectCount,
            correctCount = state.correctCount,
            wrongAttemptsCount = state.wrongAttemptsCount,
            hintsUsedCount = state.hintsUsedCount,
            earnedStars = earnedStars,
            claimKey = claimKey,
            rewardEvent = GameRewardEvent(
                rewardKey = claimKey,
                starsEarned = earnedStars,
                coinsEarned = coinsEarned,
                unlockedCosmetics = newlyUnlocked,
                alreadyClaimed = false
            )
        )
        return updatedState to result
    }

    fun calculateEarnedStars(
        firstTryCorrect: Int,
        correctTotal: Int,
        hintsUsed: Int
    ): Int {
        if (correctTotal <= 0) return 0
        val independentStars = firstTryCorrect
        val assistedBonus = if (correctTotal > firstTryCorrect) 1 else 0
        val hintAdjustment = if (hintsUsed >= 3 && independentStars > 1) 1 else 0
        return (independentStars + assistedBonus - hintAdjustment).coerceIn(1, 6)
    }

    fun isEnvironmentUnlocked(env: RacingEnvironment, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= env.requiredStars || masteredLettersCount >= env.requiredMasteredLetters

    fun isCarModelUnlocked(car: CarModelStyle, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= car.requiredStars || masteredLettersCount >= car.requiredMasteredLetters

    fun isCarColorUnlocked(color: CarColorStyle, stars: Int): Boolean =
        stars >= color.requiredStars

    fun isBalloonShapeUnlocked(shape: BalloonShapeStyle, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= shape.requiredStars || masteredLettersCount >= shape.requiredMasteredLetters

    fun isTrainThemeUnlocked(theme: TrainThemeStyle, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= theme.requiredStars || masteredLettersCount >= theme.requiredMasteredLetters

    fun isAdventureWorldUnlocked(world: AdventureWorldTheme, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= world.requiredStars || masteredLettersCount >= world.requiredMasteredLetters

    fun isSpaceshipStyleUnlocked(ship: SpaceshipStyle, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= ship.requiredStars || masteredLettersCount >= ship.requiredMasteredLetters

    fun isSpaceshipColorUnlocked(color: SpaceshipColorStyle, stars: Int): Boolean =
        stars >= color.requiredStars

    fun isRescueEnvironmentUnlocked(env: RescueEnvironment, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= env.requiredStars || masteredLettersCount >= env.requiredMasteredLetters

    fun isMemoryThemeUnlocked(theme: MemoryTheme, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= theme.requiredStars || masteredLettersCount >= theme.requiredMasteredLetters

    fun isMemoryCardBackUnlocked(back: MemoryCardBackStyle, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= back.requiredStars || masteredLettersCount >= back.requiredMasteredLetters

    fun isFishingLakeUnlocked(lake: FishingLakeTheme, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= lake.requiredStars || masteredLettersCount >= lake.requiredMasteredLetters

    fun isFishingBoatUnlocked(boat: FishingBoatStyle, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= boat.requiredStars || masteredLettersCount >= boat.requiredMasteredLetters

    fun isFishingRodUnlocked(rod: FishingRodStyle, stars: Int): Boolean =
        stars >= rod.requiredStars

    // Phase 07C: City Builder unlocks & non-overlapping grid rules
    fun isCityZoneUnlocked(zone: CityZone, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= zone.requiredStars || masteredLettersCount >= zone.requiredMasteredLetters

    fun isCityItemUnlocked(item: CityItemCatalog, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= item.requiredStars || masteredLettersCount >= item.requiredMasteredLetters

    fun syncCityUnlockedZones(state: CityWorldState, stars: Int, masteredLettersCount: Int): CityWorldState {
        val unlocked = CityZone.values()
            .filter { isCityZoneUnlocked(it, stars, masteredLettersCount) }
            .map { it.id }
            .toSet()
        return state.copy(unlockedZoneIds = state.unlockedZoneIds + unlocked)
    }

    fun placeCityItem(
        state: CityWorldState,
        slotId: String,
        itemId: String,
        colorId: String = CityHouseColor.CORAL_SUN.id,
        stars: Int = 0,
        masteredLettersCount: Int = 0,
        replaceExisting: Boolean = false
    ): Pair<CityWorldState, Boolean> {
        val slot = CityGridSlot.allSlots.firstOrNull { it.slotId == slotId } ?: return state to false
        if (!isCityZoneUnlocked(slot.zone, stars, masteredLettersCount) && slot.zone.id !in state.unlockedZoneIds) {
            return state to false
        }
        val item = CityItemCatalog.fromId(itemId)
        if (!isCityItemUnlocked(item, stars, masteredLettersCount)) {
            return state to false
        }
        val existing = state.placedItems.firstOrNull { it.slotId == slotId }
        if (existing != null && !replaceExisting) {
            return state to false
        }
        val updatedList = state.placedItems.filterNot { it.slotId == slotId } +
            PlacedCityItem(slotId = slotId, itemId = item.id, colorId = colorId)
        return state.copy(placedItems = updatedList) to true
    }

    fun moveCityItem(
        state: CityWorldState,
        fromSlotId: String,
        toSlotId: String,
        stars: Int = 0,
        masteredLettersCount: Int = 0
    ): Pair<CityWorldState, Boolean> {
        if (fromSlotId == toSlotId) return state to true
        val moving = state.placedItems.firstOrNull { it.slotId == fromSlotId } ?: return state to false
        val targetSlot = CityGridSlot.allSlots.firstOrNull { it.slotId == toSlotId } ?: return state to false
        if (!isCityZoneUnlocked(targetSlot.zone, stars, masteredLettersCount) && targetSlot.zone.id !in state.unlockedZoneIds) {
            return state to false
        }
        if (state.placedItems.any { it.slotId == toSlotId }) {
            return state to false
        }
        val updatedList = state.placedItems.map { item ->
            if (item.slotId == fromSlotId) moving.copy(slotId = toSlotId) else item
        }
        return state.copy(placedItems = updatedList) to true
    }

    fun recolorCityItem(
        state: CityWorldState,
        slotId: String,
        colorId: String
    ): CityWorldState {
        val updated = state.placedItems.map { item ->
            if (item.slotId == slotId) item.copy(colorId = colorId) else item
        }
        return state.copy(placedItems = updated)
    }

    fun removeCityItem(state: CityWorldState, slotId: String): CityWorldState {
        return state.copy(placedItems = state.placedItems.filterNot { it.slotId == slotId })
    }

    // Phase 07C: Ice Cream Shop unlocks & gentle partial-error evaluation
    fun isIceCreamShopThemeUnlocked(theme: IceCreamShopTheme, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= theme.requiredStars || masteredLettersCount >= theme.requiredMasteredLetters

    fun isIceCreamContainerUnlocked(container: IceCreamContainerStyle, stars: Int): Boolean =
        stars >= container.requiredStars

    fun isIceCreamFlavorUnlocked(flavor: IceCreamFlavor, stars: Int): Boolean =
        stars >= flavor.requiredStars

    fun isIceCreamToppingUnlocked(topping: IceCreamTopping, stars: Int): Boolean =
        stars >= topping.requiredStars

    fun isCustomerOutfitUnlocked(outfit: CustomerOutfitStyle, stars: Int): Boolean =
        stars >= outfit.requiredStars

    fun evaluateIceCreamOrder(
        expectedContainerIsCup: Boolean?,
        selectedContainerIsCup: Boolean?,
        expectedFlavorId: String,
        selectedFlavorIds: List<String>,
        expectedScoopCount: Int,
        expectedToppingId: String?,
        selectedToppingId: String?
    ): IceCreamOrderEvaluation {
        if (expectedContainerIsCup != null && selectedContainerIsCup != expectedContainerIsCup) {
            val needed = if (expectedContainerIsCup) "الْكُوبَ" else "الْبَسْكُوتَ"
            return IceCreamOrderEvaluation(
                isExactMatch = false,
                mismatchPart = IceCreamMismatchPart.CONTAINER,
                feedbackArabic = "نَحْتَاجُ إِلَى $needed! غَيِّرِ الْإِنَاءَ فَقَطْ دُونَ إِعَادَةِ الْكُلِّ."
            )
        }
        if (selectedFlavorIds.isEmpty()) {
            return IceCreamOrderEvaluation(
                isExactMatch = false,
                mismatchPart = IceCreamMismatchPart.SCOOP_COUNT,
                feedbackArabic = "أَضِفْ كُرَةَ الْآيْس كْرِيمِ أَوَّلًا!"
            )
        }
        val expectedFlavor = IceCreamFlavor.fromId(expectedFlavorId)
        val hasWrongFlavor = selectedFlavorIds.any { it != expectedFlavorId }
        if (hasWrongFlavor) {
            return IceCreamOrderEvaluation(
                isExactMatch = false,
                mismatchPart = IceCreamMismatchPart.FLAVOR,
                feedbackArabic = "قَرِيبٌ جِدًّا! اخْتَرْ نَكْهَةَ ${expectedFlavor.arabicName} (${expectedFlavor.colorArabic})!"
            )
        }
        if (selectedFlavorIds.size != expectedScoopCount) {
            val hint = if (selectedFlavorIds.size < expectedScoopCount) {
                "أَضِفْ كُرَةً إِضَافِيَّةً لِيَصْبِحَ الْعَدَدُ $expectedScoopCount!"
            } else {
                "نَحْتَاجُ إِلَى $expectedScoopCount كُرَاتٍ فَقَطْ، انْقُرْ عَلَى كُرَةٍ لِإِنْقَاصِهَا!"
            }
            return IceCreamOrderEvaluation(
                isExactMatch = false,
                mismatchPart = IceCreamMismatchPart.SCOOP_COUNT,
                feedbackArabic = hint
            )
        }
        if (expectedToppingId != null && selectedToppingId != expectedToppingId) {
            val topping = IceCreamTopping.fromId(expectedToppingId)
            return IceCreamOrderEvaluation(
                isExactMatch = false,
                mismatchPart = IceCreamMismatchPart.TOPPING,
                feedbackArabic = "النَّكْهَةُ وَالْعَدَدُ صَحِيحَانِ! بَقِيَ فَقَطْ إِضَافَةُ ${topping.arabicName}."
            )
        }
        return IceCreamOrderEvaluation(
            isExactMatch = true,
            mismatchPart = null,
            feedbackArabic = "طَلَبٌ مِثَالِيٌّ وَشَهِيٌّ! أَحْسَنْتَ!"
        )
    }

    // Phase 07C: Robot Laboratory unlocks
    fun isRobotHeadUnlocked(head: RobotHeadStyle, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= head.requiredStars || masteredLettersCount >= head.requiredMasteredLetters

    fun isRobotBodyUnlocked(body: RobotBodyStyle, stars: Int, masteredLettersCount: Int): Boolean =
        stars >= body.requiredStars || masteredLettersCount >= body.requiredMasteredLetters

    fun isRobotEyeUnlocked(eye: RobotEyeStyle, stars: Int): Boolean =
        stars >= eye.requiredStars

    fun isRobotArmUnlocked(arm: RobotArmStyle, stars: Int): Boolean =
        stars >= arm.requiredStars

    fun isRobotLegUnlocked(leg: RobotLegStyle, stars: Int): Boolean =
        stars >= leg.requiredStars

    fun isRobotAccessoryUnlocked(accessory: RobotAccessoryStyle, stars: Int): Boolean =
        stars >= accessory.requiredStars

    fun isRobotPaletteUnlocked(palette: RobotColorPalette, stars: Int): Boolean =
        stars >= palette.requiredStars

    fun unlockedCosmeticsFor(stars: Int, masteredLettersCount: Int): List<GameCosmeticItem> {
        val items = mutableListOf<GameCosmeticItem>()
        RacingEnvironment.values().forEach { env ->
            if (isEnvironmentUnlocked(env, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("env_${env.id}", "بِيئَةُ سِبَاقٍ", env.arabicName, env.unlockRequirementLabel))
            }
        }
        CarModelStyle.values().forEach { car ->
            if (isCarModelUnlocked(car, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("car_${car.id}", "سَيَّارَةٌ", car.arabicName, car.unlockRequirementLabel))
            }
        }
        BalloonShapeStyle.values().forEach { shape ->
            if (isBalloonShapeUnlocked(shape, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("balloon_${shape.id}", "شَكْلُ بَالُونٍ", shape.arabicName, shape.unlockRequirementLabel))
            }
        }
        TrainThemeStyle.values().forEach { theme ->
            if (isTrainThemeUnlocked(theme, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("train_${theme.id}", "طِرَازُ قِطَارٍ", theme.arabicName, theme.unlockRequirementLabel))
            }
        }
        AdventureWorldTheme.values().forEach { world ->
            if (isAdventureWorldUnlocked(world, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("adv_${world.id}", "عَالَمُ مُغَامَرَةٍ", world.arabicName, world.unlockRequirementLabel))
            }
        }
        SpaceshipStyle.values().forEach { ship ->
            if (isSpaceshipStyleUnlocked(ship, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("ship_${ship.id}", "مَرْكَبَةُ فَضَاءٍ", ship.arabicName, ship.unlockRequirementLabel))
            }
        }
        RescueEnvironment.values().forEach { env ->
            if (isRescueEnvironmentUnlocked(env, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("rescue_${env.id}", "بِيئَةُ إِنْقَاذٍ", env.arabicName, env.unlockRequirementLabel))
            }
        }
        MemoryTheme.values().forEach { theme ->
            if (isMemoryThemeUnlocked(theme, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("memory_theme_${theme.id}", "عَالَمُ الذَّاكِرَةِ", theme.arabicName, theme.unlockRequirementLabel))
            }
        }
        MemoryCardBackStyle.values().forEach { back ->
            if (isMemoryCardBackUnlocked(back, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("memory_back_${back.id}", "بِطَاقَةٌ سِحْرِيَّةٌ", back.arabicName, back.unlockRequirementLabel))
            }
        }
        FishingLakeTheme.values().forEach { lake ->
            if (isFishingLakeUnlocked(lake, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("fishing_lake_${lake.id}", "بُحَيْرَةُ صَيْدٍ", lake.arabicName, lake.unlockRequirementLabel))
            }
        }
        FishingBoatStyle.values().forEach { boat ->
            if (isFishingBoatUnlocked(boat, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("fishing_boat_${boat.id}", "قَارِبُ الصَّيْدِ", boat.arabicName, boat.unlockRequirementLabel))
            }
        }
        CityZone.values().forEach { zone ->
            if (isCityZoneUnlocked(zone, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("city_zone_${zone.id}", "مِنْطَقَةُ الْمَدِينَةِ", zone.arabicName, zone.unlockRequirementLabel))
            }
        }
        CityItemCatalog.values().forEach { item ->
            if (isCityItemUnlocked(item, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("city_item_${item.id}", "مَبْنَى الْمَدِينَةِ", item.arabicName, item.unlockRequirementLabel))
            }
        }
        IceCreamShopTheme.values().forEach { theme ->
            if (isIceCreamShopThemeUnlocked(theme, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("icecream_theme_${theme.id}", "مَتْجَرُ الْآيْس كْرِيمِ", theme.arabicName, theme.unlockRequirementLabel))
            }
        }
        RobotHeadStyle.values().forEach { head ->
            if (isRobotHeadUnlocked(head, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("robot_head_${head.id}", "قِطْعَةُ رُوبُوتٍ", head.arabicName, "مَفْتُوحٌ بِالتَّعَلُّمِ"))
            }
        }
        RobotBodyStyle.values().forEach { body ->
            if (isRobotBodyUnlocked(body, stars, masteredLettersCount)) {
                items.add(GameCosmeticItem("robot_body_${body.id}", "جِسْمُ رُوبُوتٍ", body.arabicName, "مَفْتُوحٌ بِالتَّعَلُّمِ"))
            }
        }
        return items
    }

    private fun unlockedCosmeticIds(stars: Int, masteredLettersCount: Int): Set<String> =
        unlockedCosmeticsFor(stars, masteredLettersCount).map { it.id }.toSet()
}
