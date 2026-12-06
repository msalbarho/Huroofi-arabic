package com.example.game

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.KidProfileEntity
import com.example.engine.SkillType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.huroofiGameDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "huroofi_game_prefs"
)

class GamePreferencesRepository private constructor(
    private val dataStore: DataStore<Preferences>
) {

    constructor(context: Context) : this(context.applicationContext.huroofiGameDataStore)

    private object Keys {
        private const val LEGACY_CAR_MODEL = "selected_car_model"
        private const val LEGACY_CAR_COLOR = "selected_car_color"
        private const val LEGACY_RACING_ENV = "selected_racing_env"
        private const val LEGACY_BALLOON_SHAPE = "selected_balloon_shape"
        private const val LEGACY_TRAIN_THEME = "selected_train_theme"
        private const val LEGACY_ADVENTURE_WORLD = "selected_adventure_world"
        private const val LEGACY_ADVENTURE_HERO = "selected_adventure_hero"
        private const val LEGACY_SPACESHIP_STYLE = "selected_spaceship_style"
        private const val LEGACY_SPACESHIP_COLOR = "selected_spaceship_color"
        private const val LEGACY_RESCUE_ENV = "selected_rescue_env"
        private const val LEGACY_MEMORY_THEME = "selected_memory_theme"
        private const val LEGACY_MEMORY_CARD_BACK = "selected_memory_card_back"
        private const val LEGACY_FISHING_LAKE = "selected_fishing_lake"
        private const val LEGACY_FISHING_BOAT = "selected_fishing_boat"
        private const val LEGACY_FISHING_ROD = "selected_fishing_rod"
        private const val LEGACY_RESCUED_ANIMALS = "rescued_animal_ids"
        private const val LEGACY_COMPLETED_RESCUE_MISSIONS = "completed_rescue_mission_ids"
        private const val LEGACY_COLLECTED_MEMORY_TREASURES = "collected_memory_treasure_ids"
        private const val LEGACY_CAUGHT_FISH_SPECIES = "caught_fish_species_ids"
        private const val LEGACY_CITY_STATE_JSON = "city_world_state_json"
        private const val LEGACY_ICE_CREAM_THEME = "selected_ice_cream_theme"
        private const val LEGACY_ICE_CREAM_CONTAINER = "selected_ice_cream_container"
        private const val LEGACY_ICE_CREAM_OUTFIT = "selected_ice_cream_outfit"
        private const val LEGACY_ICE_CREAM_ORDERS_SERVED = "ice_cream_orders_served"
        private const val LEGACY_SAVED_ROBOTS_JSON = "saved_robots_gallery_json"
        private const val LEGACY_ACTIVE_ROBOT_JSON = "active_robot_spec_json"

        val LEGACY_MIGRATED = booleanPreferencesKey("game_prefs_legacy_migrated_v4")

        fun prefix(profileId: String): String = "p_${profileId}_"

        fun carModel(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_CAR_MODEL")
        fun carColor(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_CAR_COLOR")
        fun racingEnv(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_RACING_ENV")
        fun balloonShape(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_BALLOON_SHAPE")
        fun trainTheme(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_TRAIN_THEME")
        fun adventureWorld(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_ADVENTURE_WORLD")
        fun adventureHero(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_ADVENTURE_HERO")
        fun spaceshipStyle(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_SPACESHIP_STYLE")
        fun spaceshipColor(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_SPACESHIP_COLOR")
        fun rescueEnv(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_RESCUE_ENV")
        fun memoryTheme(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_MEMORY_THEME")
        fun memoryCardBack(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_MEMORY_CARD_BACK")
        fun fishingLake(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_FISHING_LAKE")
        fun fishingBoat(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_FISHING_BOAT")
        fun fishingRod(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_FISHING_ROD")
        fun rescuedAnimals(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_RESCUED_ANIMALS")
        fun completedRescueMissions(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_COMPLETED_RESCUE_MISSIONS")
        fun collectedMemoryTreasures(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_COLLECTED_MEMORY_TREASURES")
        fun caughtFishSpecies(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_CAUGHT_FISH_SPECIES")
        fun cityStateJson(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_CITY_STATE_JSON")
        fun iceCreamTheme(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_ICE_CREAM_THEME")
        fun iceCreamContainer(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_ICE_CREAM_CONTAINER")
        fun iceCreamOutfit(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_ICE_CREAM_OUTFIT")
        fun iceCreamOrdersServed(pid: String) = intPreferencesKey("${prefix(pid)}$LEGACY_ICE_CREAM_ORDERS_SERVED")
        fun savedRobotsJson(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_SAVED_ROBOTS_JSON")
        fun activeRobotJson(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_ACTIVE_ROBOT_JSON")
        fun sessionKey(pid: String, gameType: GameType) = stringPreferencesKey("${prefix(pid)}saved_session_${gameType.name}")

        // Legacy unprefixed keys for one-time non-destructive migration
        val legacyStringKeys = listOf(
            LEGACY_CAR_MODEL to ::carModel,
            LEGACY_CAR_COLOR to ::carColor,
            LEGACY_RACING_ENV to ::racingEnv,
            LEGACY_BALLOON_SHAPE to ::balloonShape,
            LEGACY_TRAIN_THEME to ::trainTheme,
            LEGACY_ADVENTURE_WORLD to ::adventureWorld,
            LEGACY_ADVENTURE_HERO to ::adventureHero,
            LEGACY_SPACESHIP_STYLE to ::spaceshipStyle,
            LEGACY_SPACESHIP_COLOR to ::spaceshipColor,
            LEGACY_RESCUE_ENV to ::rescueEnv,
            LEGACY_MEMORY_THEME to ::memoryTheme,
            LEGACY_MEMORY_CARD_BACK to ::memoryCardBack,
            LEGACY_FISHING_LAKE to ::fishingLake,
            LEGACY_FISHING_BOAT to ::fishingBoat,
            LEGACY_FISHING_ROD to ::fishingRod,
            LEGACY_CITY_STATE_JSON to ::cityStateJson,
            LEGACY_ICE_CREAM_THEME to ::iceCreamTheme,
            LEGACY_ICE_CREAM_CONTAINER to ::iceCreamContainer,
            LEGACY_ICE_CREAM_OUTFIT to ::iceCreamOutfit,
            LEGACY_SAVED_ROBOTS_JSON to ::savedRobotsJson,
            LEGACY_ACTIVE_ROBOT_JSON to ::activeRobotJson
        )
        val legacyStringSetKeys = listOf(
            LEGACY_RESCUED_ANIMALS to ::rescuedAnimals,
            LEGACY_COMPLETED_RESCUE_MISSIONS to ::completedRescueMissions,
            LEGACY_COLLECTED_MEMORY_TREASURES to ::collectedMemoryTreasures,
            LEGACY_CAUGHT_FISH_SPECIES to ::caughtFishSpecies
        )
        val legacyOrdersKey = intPreferencesKey(LEGACY_ICE_CREAM_ORDERS_SERVED)
    }

    val customizationFlow: Flow<GameCustomizationState> =
        customizationFlowForProfile(KidProfileEntity.DEFAULT_PROFILE_ID)

    fun customizationFlowForProfile(profileId: String): Flow<GameCustomizationState> = dataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
            GameCustomizationState(
                selectedCarModel = CarModelStyle.fromId(prefs[Keys.carModel(profileId)]),
                selectedCarColor = CarColorStyle.fromId(prefs[Keys.carColor(profileId)]),
                selectedRacingEnvironment = RacingEnvironment.fromId(prefs[Keys.racingEnv(profileId)]),
                selectedBalloonShape = BalloonShapeStyle.fromId(prefs[Keys.balloonShape(profileId)]),
                selectedTrainTheme = TrainThemeStyle.fromId(prefs[Keys.trainTheme(profileId)]),
                selectedAdventureWorld = AdventureWorldTheme.fromId(prefs[Keys.adventureWorld(profileId)]),
                selectedAdventureHero = AdventureHeroChoice.fromId(prefs[Keys.adventureHero(profileId)]),
                selectedSpaceshipStyle = SpaceshipStyle.fromId(prefs[Keys.spaceshipStyle(profileId)]),
                selectedSpaceshipColor = SpaceshipColorStyle.fromId(prefs[Keys.spaceshipColor(profileId)]),
                selectedRescueEnvironment = RescueEnvironment.fromId(prefs[Keys.rescueEnv(profileId)]),
                selectedMemoryTheme = MemoryTheme.fromId(prefs[Keys.memoryTheme(profileId)]),
                selectedMemoryCardBack = MemoryCardBackStyle.fromId(prefs[Keys.memoryCardBack(profileId)]),
                selectedFishingLake = FishingLakeTheme.fromId(prefs[Keys.fishingLake(profileId)]),
                selectedFishingBoat = FishingBoatStyle.fromId(prefs[Keys.fishingBoat(profileId)]),
                selectedFishingRod = FishingRodStyle.fromId(prefs[Keys.fishingRod(profileId)]),
                rescuedAnimalIds = prefs[Keys.rescuedAnimals(profileId)] ?: emptySet(),
                completedRescueMissionIds = prefs[Keys.completedRescueMissions(profileId)] ?: emptySet(),
                collectedMemoryTreasureIds = prefs[Keys.collectedMemoryTreasures(profileId)] ?: emptySet(),
                caughtFishSpeciesIds = prefs[Keys.caughtFishSpecies(profileId)] ?: emptySet(),
                cityState = prefs[Keys.cityStateJson(profileId)]?.let { decodeCityStateJson(it) } ?: CityWorldState(),
                selectedIceCreamShopTheme = IceCreamShopTheme.fromId(prefs[Keys.iceCreamTheme(profileId)]),
                selectedIceCreamContainer = IceCreamContainerStyle.fromId(prefs[Keys.iceCreamContainer(profileId)]),
                selectedCustomerOutfit = CustomerOutfitStyle.fromId(prefs[Keys.iceCreamOutfit(profileId)]),
                iceCreamOrdersServed = prefs[Keys.iceCreamOrdersServed(profileId)] ?: 0,
                savedRobots = prefs[Keys.savedRobotsJson(profileId)]?.let { decodeRobotsListJson(it) } ?: emptyList(),
                activeRobotSpec = prefs[Keys.activeRobotJson(profileId)]?.let { decodeRobotJson(it) } ?: SavedRobotSpec.defaultRobot()
            )
        }

    fun savedSessionFlow(
        gameType: GameType,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ): Flow<GameSessionState?> = dataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
            prefs[Keys.sessionKey(profileId, gameType)]?.let { decodeSessionJson(it) }
        }

    suspend fun getSavedSessionOnce(
        gameType: GameType,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ): GameSessionState? {
        return savedSessionFlow(gameType, profileId).first()
    }

    /**
     * Idempotent, atomic one-time migration of pre-Phase-09 unprefixed game preferences,
     * collections, city world, saved robots, and saved sessions into [targetProfileId].
     */
    suspend fun migrateLegacyGlobalDataToProfileIfNeeded(
        targetProfileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            if (prefs[Keys.LEGACY_MIGRATED] == true) return@edit

            Keys.legacyStringKeys.forEach { (legacyName, targetKeyFn) ->
                val legacyKey = stringPreferencesKey(legacyName)
                val legacyVal = prefs[legacyKey]
                if (legacyVal != null) {
                    val targetKey = targetKeyFn(targetProfileId)
                    if (prefs[targetKey] == null) {
                        prefs[targetKey] = legacyVal
                    }
                    prefs.remove(legacyKey)
                }
            }

            Keys.legacyStringSetKeys.forEach { (legacyName, targetKeyFn) ->
                val legacyKey = stringSetPreferencesKey(legacyName)
                val legacyVal = prefs[legacyKey]
                if (legacyVal != null) {
                    val targetKey = targetKeyFn(targetProfileId)
                    if (prefs[targetKey] == null) {
                        prefs[targetKey] = legacyVal
                    }
                    prefs.remove(legacyKey)
                }
            }

            val legacyOrders = prefs[Keys.legacyOrdersKey]
            if (legacyOrders != null) {
                val targetOrdersKey = Keys.iceCreamOrdersServed(targetProfileId)
                if (prefs[targetOrdersKey] == null) {
                    prefs[targetOrdersKey] = legacyOrders
                }
                prefs.remove(Keys.legacyOrdersKey)
            }

            GameType.values().forEach { gt ->
                val legacySessionKey = stringPreferencesKey("saved_session_${gt.name}")
                val legacySession = prefs[legacySessionKey]
                if (legacySession != null) {
                    val targetSessionKey = Keys.sessionKey(targetProfileId, gt)
                    if (prefs[targetSessionKey] == null) {
                        prefs[targetSessionKey] = legacySession
                    }
                    prefs.remove(legacySessionKey)
                }
            }

            prefs[Keys.LEGACY_MIGRATED] = true
        }
    }

    suspend fun deleteProfileData(profileId: String) {
        val prefix = Keys.prefix(profileId)
        dataStore.edit { prefs: MutablePreferences ->
            val keysToRemove = prefs.asMap().keys.filter { it.name.startsWith(prefix) }
            keysToRemove.forEach { prefs.remove(it) }
        }
    }

    suspend fun clearAllData() {
        dataStore.edit { prefs ->
            prefs.clear()
            prefs[Keys.LEGACY_MIGRATED] = true
        }
    }

    suspend fun exportProfilePreferencesSnapshot(profileId: String): JSONArray {
        val prefs = dataStore.data.catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }.first()
        return com.example.audio.AudioPreferencesRepository.encodePrefixedPreferencesSnapshot(
            prefs = prefs,
            prefix = Keys.prefix(profileId)
        )
    }

    suspend fun replaceProfilePreferencesSnapshot(profileId: String, entries: JSONArray) {
        val prefix = Keys.prefix(profileId)
        dataStore.edit { prefs ->
            prefs.asMap().keys.filter { it.name.startsWith(prefix) }.forEach { prefs.remove(it) }
            com.example.audio.AudioPreferencesRepository.applyPrefixedPreferencesSnapshot(prefs, prefix, entries)
        }
    }

    suspend fun saveSession(
        state: GameSessionState,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        val serialized = encodeSessionJson(state)
        dataStore.edit { prefs ->
            prefs[Keys.sessionKey(profileId, state.gameType)] = serialized
        }
    }

    suspend fun clearSession(
        gameType: GameType,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            prefs.remove(Keys.sessionKey(profileId, gameType))
        }
    }

    suspend fun setCarModel(model: CarModelStyle, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.carModel(profileId)] = model.id }
    }

    suspend fun setCarColor(color: CarColorStyle, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.carColor(profileId)] = color.id }
    }

    suspend fun setRacingEnvironment(env: RacingEnvironment, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.racingEnv(profileId)] = env.id }
    }

    suspend fun setBalloonShape(shape: BalloonShapeStyle, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.balloonShape(profileId)] = shape.id }
    }

    suspend fun setTrainTheme(theme: TrainThemeStyle, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.trainTheme(profileId)] = theme.id }
    }

    suspend fun setAdventureWorld(world: AdventureWorldTheme, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.adventureWorld(profileId)] = world.id }
    }

    suspend fun setAdventureHero(hero: AdventureHeroChoice, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.adventureHero(profileId)] = hero.id }
    }

    suspend fun setSpaceshipStyle(style: SpaceshipStyle, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.spaceshipStyle(profileId)] = style.id }
    }

    suspend fun setSpaceshipColor(color: SpaceshipColorStyle, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.spaceshipColor(profileId)] = color.id }
    }

    suspend fun setRescueEnvironment(env: RescueEnvironment, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.rescueEnv(profileId)] = env.id }
    }

    suspend fun setMemoryTheme(theme: MemoryTheme, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.memoryTheme(profileId)] = theme.id }
    }

    suspend fun setMemoryCardBack(back: MemoryCardBackStyle, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.memoryCardBack(profileId)] = back.id }
    }

    suspend fun setFishingLake(lake: FishingLakeTheme, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.fishingLake(profileId)] = lake.id }
    }

    suspend fun setFishingBoat(boat: FishingBoatStyle, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.fishingBoat(profileId)] = boat.id }
    }

    suspend fun setFishingRod(rod: FishingRodStyle, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.fishingRod(profileId)] = rod.id }
    }

    suspend fun recordRescuedAnimal(
        animalId: String,
        missionKindId: String? = null,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.rescuedAnimals(profileId)] = (prefs[Keys.rescuedAnimals(profileId)] ?: emptySet()) + animalId
            if (!missionKindId.isNullOrBlank()) {
                prefs[Keys.completedRescueMissions(profileId)] =
                    (prefs[Keys.completedRescueMissions(profileId)] ?: emptySet()) + missionKindId
            }
        }
    }

    suspend fun recordCollectedMemoryTreasure(
        treasureId: String,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.collectedMemoryTreasures(profileId)] =
                (prefs[Keys.collectedMemoryTreasures(profileId)] ?: emptySet()) + treasureId
        }
    }

    suspend fun recordCaughtFishSpecies(
        speciesId: String,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.caughtFishSpecies(profileId)] =
                (prefs[Keys.caughtFishSpecies(profileId)] ?: emptySet()) + speciesId
        }
    }

    suspend fun saveCityState(
        cityState: CityWorldState,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        val serialized = encodeCityStateJson(cityState)
        dataStore.edit { prefs ->
            prefs[Keys.cityStateJson(profileId)] = serialized
        }
    }

    suspend fun awardCityBuildTokens(
        missionKey: String,
        tokens: Int,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        if (tokens <= 0) return
        dataStore.edit { prefs ->
            val current = prefs[Keys.cityStateJson(profileId)]?.let { decodeCityStateJson(it) } ?: CityWorldState()
            if (missionKey !in current.completedMissionKeys) {
                val updated = current.copy(
                    buildTokensEarned = current.buildTokensEarned + tokens,
                    completedMissionKeys = current.completedMissionKeys + missionKey
                )
                prefs[Keys.cityStateJson(profileId)] = encodeCityStateJson(updated)
            }
        }
    }

    suspend fun setIceCreamShopTheme(
        theme: IceCreamShopTheme,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { it[Keys.iceCreamTheme(profileId)] = theme.id }
    }

    suspend fun setIceCreamContainer(
        container: IceCreamContainerStyle,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { it[Keys.iceCreamContainer(profileId)] = container.id }
    }

    suspend fun setCustomerOutfit(
        outfit: CustomerOutfitStyle,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { it[Keys.iceCreamOutfit(profileId)] = outfit.id }
    }

    suspend fun incrementIceCreamOrdersServed(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { prefs ->
            val cur = prefs[Keys.iceCreamOrdersServed(profileId)] ?: 0
            prefs[Keys.iceCreamOrdersServed(profileId)] = cur + 1
        }
    }

    suspend fun saveOrUpdateRobot(
        spec: SavedRobotSpec,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            val existing = prefs[Keys.savedRobotsJson(profileId)]?.let { decodeRobotsListJson(it) } ?: emptyList()
            val updated = existing.filterNot { it.robotId == spec.robotId } + spec
            prefs[Keys.savedRobotsJson(profileId)] = encodeRobotsListJson(updated)
            prefs[Keys.activeRobotJson(profileId)] = encodeRobotJson(spec).toString()
        }
    }

    suspend fun setActiveRobot(
        spec: SavedRobotSpec,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.activeRobotJson(profileId)] = encodeRobotJson(spec).toString()
        }
    }

    suspend fun deleteSavedRobot(
        robotId: String,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            val existing = prefs[Keys.savedRobotsJson(profileId)]?.let { decodeRobotsListJson(it) } ?: emptyList()
            prefs[Keys.savedRobotsJson(profileId)] = encodeRobotsListJson(existing.filterNot { it.robotId == robotId })
        }
    }

    companion object {
        @VisibleForTesting
        fun createForTesting(dataStore: DataStore<Preferences>): GamePreferencesRepository {
            return GamePreferencesRepository(dataStore)
        }

        fun encodeCityStateJson(state: CityWorldState): String {
            val root = JSONObject().apply {
                val placedArr = JSONArray()
                state.placedItems.forEach { item ->
                    placedArr.put(
                        JSONObject().apply {
                            put("slotId", item.slotId)
                            put("itemId", item.itemId)
                            put("colorId", item.colorId)
                        }
                    )
                }
                put("placedItems", placedArr)
                put("unlockedZoneIds", JSONArray(state.unlockedZoneIds.toList()))
                put("buildTokensEarned", state.buildTokensEarned)
                put("completedMissionKeys", JSONArray(state.completedMissionKeys.toList()))
            }
            return root.toString()
        }

        fun decodeCityStateJson(json: String): CityWorldState? {
            return try {
                val root = JSONObject(json)
                val placedArr = root.optJSONArray("placedItems") ?: JSONArray()
                val placed = mutableListOf<PlacedCityItem>()
                for (i in 0 until placedArr.length()) {
                    val o = placedArr.getJSONObject(i)
                    placed.add(
                        PlacedCityItem(
                            slotId = o.getString("slotId"),
                            itemId = o.getString("itemId"),
                            colorId = o.optString("colorId", CityHouseColor.CORAL_SUN.id)
                        )
                    )
                }
                val zonesArr = root.optJSONArray("unlockedZoneIds") ?: JSONArray()
                val zones = mutableSetOf(CityZone.SUNNY_SQUARE.id)
                for (i in 0 until zonesArr.length()) {
                    zones.add(zonesArr.getString(i))
                }
                val missionsArr = root.optJSONArray("completedMissionKeys") ?: JSONArray()
                val missions = mutableSetOf<String>()
                for (i in 0 until missionsArr.length()) {
                    missions.add(missionsArr.getString(i))
                }
                CityWorldState(
                    placedItems = placed,
                    unlockedZoneIds = zones,
                    buildTokensEarned = root.optInt("buildTokensEarned", 2),
                    completedMissionKeys = missions
                )
            } catch (_: Exception) {
                null
            }
        }

        private fun encodeRobotJson(spec: SavedRobotSpec): JSONObject = JSONObject().apply {
            put("robotId", spec.robotId)
            put("nameArabic", spec.nameArabic)
            put("headStyle", spec.headStyle.id)
            put("bodyStyle", spec.bodyStyle.id)
            put("eyeStyle", spec.eyeStyle.id)
            put("armStyle", spec.armStyle.id)
            put("legStyle", spec.legStyle.id)
            put("accessoryStyle", spec.accessoryStyle.id)
            put("colorPalette", spec.colorPalette.id)
            put("favoriteAction", spec.favoriteAction.id)
        }

        private fun decodeRobotJson(json: String): SavedRobotSpec? {
            return try {
                val o = JSONObject(json)
                SavedRobotSpec(
                    robotId = o.getString("robotId"),
                    nameArabic = o.optString("nameArabic", "صَدِيقِي الْآلِيُّ"),
                    headStyle = RobotHeadStyle.fromId(o.optString("headStyle")),
                    bodyStyle = RobotBodyStyle.fromId(o.optString("bodyStyle")),
                    eyeStyle = RobotEyeStyle.fromId(o.optString("eyeStyle")),
                    armStyle = RobotArmStyle.fromId(o.optString("armStyle")),
                    legStyle = RobotLegStyle.fromId(o.optString("legStyle")),
                    accessoryStyle = RobotAccessoryStyle.fromId(o.optString("accessoryStyle")),
                    colorPalette = RobotColorPalette.fromId(o.optString("colorPalette")),
                    favoriteAction = RobotDanceMove.fromId(o.optString("favoriteAction"))
                )
            } catch (_: Exception) {
                null
            }
        }

        private fun encodeRobotsListJson(list: List<SavedRobotSpec>): String {
            val arr = JSONArray()
            list.forEach { arr.put(encodeRobotJson(it)) }
            return arr.toString()
        }

        private fun decodeRobotsListJson(json: String): List<SavedRobotSpec> {
            return try {
                val arr = JSONArray(json)
                val out = mutableListOf<SavedRobotSpec>()
                for (i in 0 until arr.length()) {
                    decodeRobotJson(arr.getJSONObject(i).toString())?.let { out.add(it) }
                }
                out
            } catch (_: Exception) {
                emptyList()
            }
        }

        fun encodeSessionJson(state: GameSessionState): String {
            val root = JSONObject().apply {
                put("sessionId", state.sessionId)
                put("gameType", state.gameType.name)
                put("difficulty", state.difficulty.name)
                put("environmentId", state.environmentId)
                put("currentChallengeIndex", state.currentChallengeIndex)
                put("score", state.score)
                put("firstTryCorrectCount", state.firstTryCorrectCount)
                put("correctCount", state.correctCount)
                put("wrongAttemptsCount", state.wrongAttemptsCount)
                put("hintsUsedCount", state.hintsUsedCount)
                put("currentChallengeHadMistake", state.currentChallengeHadMistake)
                put("currentChallengeHintLevel", state.currentChallengeHintLevel)
                put("rewardClaimed", state.rewardClaimed)
                put("pauseState", state.pauseState.name)
                put("startedAtMillis", state.startedAtMillis)
                put("recordedChallengeKeys", JSONArray(state.recordedChallengeKeys.toList()))

                val progressObj = JSONObject()
                state.gameSpecificProgress.forEach { (k, v) -> progressObj.put(k, v) }
                put("gameSpecificProgress", progressObj)

                val challengesArr = JSONArray()
                state.challenges.forEach { ch ->
                    val chObj = JSONObject().apply {
                        put("challengeId", ch.challengeId)
                        put("gameType", ch.gameType.name)
                        put("kind", ch.kind.name)
                        put("difficulty", ch.difficulty.name)
                        put("promptTitleAr", ch.promptTitleAr)
                        put("promptAudioText", ch.promptAudioText)
                        put("requiredCorrectCount", ch.requiredCorrectCount)
                        if (ch.missingSlotIndex != null) put("missingSlotIndex", ch.missingSlotIndex)
                        put("sequencePartsRightToLeft", JSONArray(ch.sequencePartsRightToLeft))

                        val targetObj = JSONObject().apply {
                            put("targetId", ch.target.targetId)
                            put("skillType", ch.target.skillType.name)
                            put("linkedLetterChar", ch.target.linkedLetterChar ?: "")
                            put("displayArabic", ch.target.displayArabic)
                            put("spokenPromptArabic", ch.target.spokenPromptArabic)
                            put("spokenHintArabic", ch.target.spokenHintArabic)
                            put("illustrationKey", ch.target.illustrationKey ?: "")
                        }
                        put("target", targetObj)

                        val optsArr = JSONArray()
                        ch.options.forEach { opt -> optsArr.put(encodeOption(opt)) }
                        put("options", optsArr)

                        val verifyArr = JSONArray()
                        ch.verificationOptions.forEach { opt -> verifyArr.put(encodeOption(opt)) }
                        put("verificationOptions", verifyArr)
                    }
                    challengesArr.put(chObj)
                }
                put("challenges", challengesArr)
            }
            return root.toString()
        }

        private fun encodeOption(opt: GameOption): JSONObject = JSONObject().apply {
            put("id", opt.id)
            put("displayText", opt.displayText)
            put("subText", opt.subText ?: "")
            put("illustrationKey", opt.illustrationKey ?: "")
            put("isCorrect", opt.isCorrect)
            put("targetChar", opt.targetChar ?: "")
            put("requiredCount", opt.requiredCount)
            put("categoryId", opt.categoryId ?: "")
            put("pairKey", opt.pairKey ?: "")
            put("isAudioOnly", opt.isAudioOnly)
            put("animalId", opt.animalId ?: "")
        }

        private fun decodeOption(o: JSONObject): GameOption = GameOption(
            id = o.getString("id"),
            displayText = o.getString("displayText"),
            subText = o.optString("subText", "").ifBlank { null },
            illustrationKey = o.optString("illustrationKey", "").ifBlank { null },
            isCorrect = o.getBoolean("isCorrect"),
            targetChar = o.optString("targetChar", "").ifBlank { null },
            requiredCount = o.optInt("requiredCount", 1),
            categoryId = o.optString("categoryId", "").ifBlank { null },
            pairKey = o.optString("pairKey", "").ifBlank { null },
            isAudioOnly = o.optBoolean("isAudioOnly", false),
            animalId = o.optString("animalId", "").ifBlank { null }
        )

        fun decodeSessionJson(json: String): GameSessionState? {
            return try {
                val root = JSONObject(json)
                val gameType = GameType.valueOf(root.getString("gameType"))
                val difficulty = GameDifficulty.valueOf(root.getString("difficulty"))
                val pauseState = GamePauseState.valueOf(root.getString("pauseState"))

                val recordedArr = root.optJSONArray("recordedChallengeKeys") ?: JSONArray()
                val recordedSet = mutableSetOf<String>()
                for (i in 0 until recordedArr.length()) {
                    recordedSet.add(recordedArr.getString(i))
                }

                val progressObj = root.optJSONObject("gameSpecificProgress") ?: JSONObject()
                val progressMap = mutableMapOf<String, String>()
                val keysIter = progressObj.keys()
                while (keysIter.hasNext()) {
                    val k = keysIter.next()
                    progressMap[k] = progressObj.optString(k, "")
                }

                val challengesArr = root.getJSONArray("challenges")
                val challenges = mutableListOf<GameChallenge>()
                for (i in 0 until challengesArr.length()) {
                    val chObj = challengesArr.getJSONObject(i)
                    val targetObj = chObj.getJSONObject("target")
                    val target = GameLearningTarget(
                        targetId = targetObj.getString("targetId"),
                        skillType = SkillType.valueOf(targetObj.getString("skillType")),
                        linkedLetterChar = targetObj.optString("linkedLetterChar", "").ifBlank { null },
                        displayArabic = targetObj.getString("displayArabic"),
                        spokenPromptArabic = targetObj.getString("spokenPromptArabic"),
                        spokenHintArabic = targetObj.getString("spokenHintArabic"),
                        illustrationKey = targetObj.optString("illustrationKey", "").ifBlank { null }
                    )

                    val seqArr = chObj.optJSONArray("sequencePartsRightToLeft") ?: JSONArray()
                    val seqList = mutableListOf<String>()
                    for (j in 0 until seqArr.length()) {
                        seqList.add(seqArr.getString(j))
                    }

                    val optsArr = chObj.getJSONArray("options")
                    val opts = mutableListOf<GameOption>()
                    for (j in 0 until optsArr.length()) {
                        opts.add(decodeOption(optsArr.getJSONObject(j)))
                    }

                    val verifyArr = chObj.optJSONArray("verificationOptions") ?: JSONArray()
                    val verifyOpts = mutableListOf<GameOption>()
                    for (j in 0 until verifyArr.length()) {
                        verifyOpts.add(decodeOption(verifyArr.getJSONObject(j)))
                    }

                    val missingIdx = if (chObj.has("missingSlotIndex")) chObj.getInt("missingSlotIndex") else null
                    challenges.add(
                        GameChallenge(
                            challengeId = chObj.getString("challengeId"),
                            gameType = GameType.valueOf(chObj.getString("gameType")),
                            kind = GameChallengeKind.valueOf(chObj.getString("kind")),
                            difficulty = GameDifficulty.valueOf(chObj.getString("difficulty")),
                            target = target,
                            promptTitleAr = chObj.getString("promptTitleAr"),
                            promptAudioText = chObj.getString("promptAudioText"),
                            options = opts,
                            sequencePartsRightToLeft = seqList,
                            missingSlotIndex = missingIdx,
                            requiredCorrectCount = chObj.optInt("requiredCorrectCount", 1),
                            verificationOptions = verifyOpts
                        )
                    )
                }

                GameSessionState(
                    sessionId = root.getString("sessionId"),
                    gameType = gameType,
                    difficulty = difficulty,
                    environmentId = root.optString("environmentId", RacingEnvironment.MEADOW.id),
                    challenges = challenges,
                    currentChallengeIndex = root.optInt("currentChallengeIndex", 0),
                    score = root.optInt("score", 0),
                    firstTryCorrectCount = root.optInt("firstTryCorrectCount", 0),
                    correctCount = root.optInt("correctCount", 0),
                    wrongAttemptsCount = root.optInt("wrongAttemptsCount", 0),
                    hintsUsedCount = root.optInt("hintsUsedCount", 0),
                    currentChallengeHadMistake = root.optBoolean("currentChallengeHadMistake", false),
                    currentChallengeHintLevel = root.optInt("currentChallengeHintLevel", 0),
                    recordedChallengeKeys = recordedSet,
                    rewardClaimed = root.optBoolean("rewardClaimed", false),
                    pauseState = pauseState,
                    startedAtMillis = root.optLong("startedAtMillis", 0L),
                    gameSpecificProgress = progressMap
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}
