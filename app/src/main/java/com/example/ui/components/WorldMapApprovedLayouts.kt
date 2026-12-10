package com.example.ui.components

// Final v3 placements. The values retain the precision of the supplied exports.
private val approvedLayouts = mapOf(
    WorldMapMode.PHONE_PORTRAIT to WorldMapLayoutSnapshot(
        landmarks = listOf(
            WorldMapLandmarkPlacement(WorldMapIds.LETTERS, 0.8038409352302551f, 0.16294653713703156f, 0.30000001192092896f, 1.0f),
            WorldMapLandmarkPlacement(WorldMapIds.PRONUNCIATION, 0.2808988094329834f, 0.2315552681684494f, 0.30000001192092896f, 2.0f),
            WorldMapLandmarkPlacement(WorldMapIds.PHONETIC, 0.7922045588493347f, 0.3388756811618805f, 0.30000001192092896f, 3.0f),
            WorldMapLandmarkPlacement(WorldMapIds.TRACING, 0.26340141892433167f, 0.4199484586715698f, 0.30000001192092896f, 4.0f),
            WorldMapLandmarkPlacement(WorldMapIds.HARAKAT, 0.754631757736206f, 0.5206660032272339f, 0.2810894846916199f, 5.0f),
            WorldMapLandmarkPlacement(WorldMapIds.WORDS, 0.3069813847541809f, 0.6228945255279541f, 0.30000001192092896f, 6.0f),
            WorldMapLandmarkPlacement(WorldMapIds.READING, 0.7847709059715271f, 0.7241613268852234f, 0.30000001192092896f, 7.0f),
            WorldMapLandmarkPlacement(WorldMapIds.STORIES, 0.3397214710712433f, 0.8221094608306885f, 0.30000001192092896f, 9.0f),
            WorldMapLandmarkPlacement(WorldMapIds.GAMES, 0.8078315258026123f, 0.9339429140090942f, 0.30000001192092896f, 10.0f),
            WorldMapLandmarkPlacement(WorldMapIds.ACHIEVEMENTS, 0.4503552317619324f, 0.9956566691398621f, 0.30000001192092896f, 11.0f),
        ),
        companion = WorldMapLandmarkPlacement(WorldMapIds.COMPANION, 0.15856453776359558f, 1.0f, 0.30312564969062805f, 8.0f)
    ),
    WorldMapMode.PHONE_LANDSCAPE to WorldMapLayoutSnapshot(
        landmarks = listOf(
            WorldMapLandmarkPlacement(WorldMapIds.LETTERS, 0.8025555610656738f, 0.17369972169399261f, 0.3253627121448517f, 1.0f),
            WorldMapLandmarkPlacement(WorldMapIds.PRONUNCIATION, 0.2714257538318634f, 0.23101070523262024f, 0.32057052850723267f, 2.0f),
            WorldMapLandmarkPlacement(WorldMapIds.PHONETIC, 0.773161768913269f, 0.3415396213531494f, 0.3293774425983429f, 3.0f),
            WorldMapLandmarkPlacement(WorldMapIds.TRACING, 0.2654350697994232f, 0.4059999883174896f, 0.32325875759124756f, 4.0f),
            WorldMapLandmarkPlacement(WorldMapIds.HARAKAT, 0.733968198299408f, 0.5004951357841492f, 0.3293774425983429f, 5.0f),
            WorldMapLandmarkPlacement(WorldMapIds.WORDS, 0.26621922850608826f, 0.6018264293670654f, 0.3270622491836548f, 6.0f),
            WorldMapLandmarkPlacement(WorldMapIds.READING, 0.8199999928474426f, 0.7160000205039978f, 0.3154863715171814f, 7.0f),
            WorldMapLandmarkPlacement(WorldMapIds.STORIES, 0.32463064789772034f, 0.8143327832221985f, 0.3287159204483032f, 9.0f),
            WorldMapLandmarkPlacement(WorldMapIds.GAMES, 0.8077369332313538f, 0.9336118102073669f, 0.3264007866382599f, 10.0f),
            WorldMapLandmarkPlacement(WorldMapIds.ACHIEVEMENTS, 0.4503552317619324f, 0.9956566691398621f, 0.3264007866382599f, 11.0f),
        ),
        companion = WorldMapLandmarkPlacement(WorldMapIds.COMPANION, 0.09440723061561584f, 0.9988426566123962f, 0.41140076518058777f, 8.0f)
    ),
    WorldMapMode.TABLET_PORTRAIT to WorldMapLayoutSnapshot(
        landmarks = listOf(
            WorldMapLandmarkPlacement(WorldMapIds.LETTERS, 0.7428051233291626f, 0.18242503702640533f, 0.25f, 1.0f),
            WorldMapLandmarkPlacement(WorldMapIds.PRONUNCIATION, 0.3046521246433258f, 0.23721033334732056f, 0.25f, 2.0f),
            WorldMapLandmarkPlacement(WorldMapIds.PHONETIC, 0.7317502498626709f, 0.36140623688697815f, 0.25f, 3.0f),
            WorldMapLandmarkPlacement(WorldMapIds.TRACING, 0.2830505967140198f, 0.4291554093360901f, 0.25f, 4.0f),
            WorldMapLandmarkPlacement(WorldMapIds.HARAKAT, 0.7250387668609619f, 0.5389429926872253f, 0.25f, 5.0f),
            WorldMapLandmarkPlacement(WorldMapIds.WORDS, 0.31082436442375183f, 0.6274160742759705f, 0.25f, 6.0f),
            WorldMapLandmarkPlacement(WorldMapIds.READING, 0.7848266959190369f, 0.7441735863685608f, 0.25f, 7.0f),
            WorldMapLandmarkPlacement(WorldMapIds.STORIES, 0.2862788438796997f, 0.8294185400009155f, 0.25f, 9.0f),
            WorldMapLandmarkPlacement(WorldMapIds.GAMES, 0.7641934156417847f, 0.9602428078651428f, 0.25f, 10.0f),
            WorldMapLandmarkPlacement(WorldMapIds.ACHIEVEMENTS, 0.4628719687461853f, 1.0f, 0.25f, 11.0f),
        ),
        companion = WorldMapLandmarkPlacement(WorldMapIds.COMPANION, 0.12917590141296387f, 1.0f, 0.25835180282592773f, 8.0f)
    ),
    WorldMapMode.TABLET_LANDSCAPE to WorldMapLayoutSnapshot(
        landmarks = listOf(
            WorldMapLandmarkPlacement(WorldMapIds.LETTERS, 0.7428051233291626f, 0.18242503702640533f, 0.283642053604126f, 1.0f),
            WorldMapLandmarkPlacement(WorldMapIds.PRONUNCIATION, 0.3046521246433258f, 0.23721033334732056f, 0.28836575150489807f, 2.0f),
            WorldMapLandmarkPlacement(WorldMapIds.PHONETIC, 0.7317502498626709f, 0.36140623688697815f, 0.28075873851776123f, 3.0f),
            WorldMapLandmarkPlacement(WorldMapIds.TRACING, 0.2830505967140198f, 0.4291554093360901f, 0.2840661406517029f, 4.0f),
            WorldMapLandmarkPlacement(WorldMapIds.HARAKAT, 0.7250387668609619f, 0.5389429926872253f, 0.27811282873153687f, 5.0f),
            WorldMapLandmarkPlacement(WorldMapIds.WORDS, 0.33063942193984985f, 0.6372795701026917f, 0.2900194227695465f, 6.0f),
            WorldMapLandmarkPlacement(WorldMapIds.READING, 0.7561784982681274f, 0.7544530034065247f, 0.2767898738384247f, 7.0f),
            WorldMapLandmarkPlacement(WorldMapIds.STORIES, 0.3048991858959198f, 0.8441146016120911f, 0.25f, 9.0f),
            WorldMapLandmarkPlacement(WorldMapIds.GAMES, 0.7641934156417847f, 0.9602428078651428f, 0.28224706649780273f, 10.0f),
            WorldMapLandmarkPlacement(WorldMapIds.ACHIEVEMENTS, 0.4628719687461853f, 1.0f, 0.25f, 11.0f),
        ),
        companion = WorldMapLandmarkPlacement(WorldMapIds.COMPANION, 0.07999999821186066f, 1.0f, 0.3627820909023285f, 8.0f)
    ),
)

fun approvedWorldMapLayout(mode: WorldMapMode): WorldMapLayoutSnapshot = approvedLayouts.getValue(mode)
