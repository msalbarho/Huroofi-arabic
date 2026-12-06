package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.AmberDark
import com.example.ui.theme.ButtonGoldShadow
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldBevelLight
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.MeadowHighlight
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.VibrantPink
import com.example.ui.theme.WarmOrange
import com.example.ui.theme.WoodPlaqueBottom
import com.example.ui.theme.WoodPlaqueShadow
import com.example.ui.theme.WoodPlaqueTop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Phase 10C.1 extended 2.5D vector illustrations for 125 additional concrete Arabic vocabulary words.
 * Purely abstract feelings/verbs remain honestly unillustrated (`hasVerifiedVisualAsset = false`).
 */
object VocabularyVectorArtworkExtended {

    val extendedKeys: Set<String> = setOf(
        // Fruits (1)
        "مِشْمِشٌ",
        // Vegetables (7)
        "خَسٌّ", "بَازِلَّاءُ", "سَبَانِخُ", "كُوسَا", "فُجْلٌ", "نَعْنَاعٌ", "زَيْتُونٌ",
        // Food & Drink (12)
        "أَرُزٌّ", "سُكَّرٌ", "لَبَنٌ", "مُرَبًّى", "زُبْدَةٌ", "بَسْكَوِيتٌ",
        "لَحْمٌ", "دَجَاجٌ", "مُثَلَّجَاتٌ", "قَهْوَةٌ", "زَيْتٌ", "دَقِيقٌ",
        // Colors (3)
        "ذَهَبِيٌّ", "فِضِّيٌّ", "سَمَاوِيٌّ",
        // Shapes (2)
        "خَطٌّ", "نُقْطَةٌ",
        // Numbers (3)
        "صِفْرٌ", "نِصْفٌ", "مِائَةٌ",
        // Clothes (7)
        "حِزَامٌ", "وِشَاحٌ", "قُفَّازٌ", "مَنَامَةٌ", "زِرٌّ", "جَيْبٌ", "ثِيَابٌ",
        // Body Parts (8)
        "رَأْسٌ", "وَجْهٌ", "لِسَانٌ", "سِنٌّ", "إِصْبَعٌ", "ذِرَاعٌ", "رُكْبَةٌ", "كَتِفٌ",
        // Home & Kitchen (15)
        "سَجَّادَةٌ", "مَطْبَخٌ", "غُرْفَةٌ", "مِلْعَقَةٌ", "كُوبٌ", "قِدْرٌ", "صَحْنٌ",
        "شَوْكَةٌ", "بَطَّانِيَّةٌ", "أَرِيكَةٌ", "سِتَارٌ", "إِبْرِيقٌ", "دَلْوٌ", "حَبْلٌ", "غِطَاءٌ",
        // Nature (8)
        "سَمَاءٌ", "ذَهَبٌ", "عُشٌّ", "بُحَيْرَةٌ", "صَخْرَةٌ", "رَمْلٌ", "أَرْضٌ", "بِئْرٌ",
        // Places (15)
        "حَدِيقَةٌ", "غَابَةٌ", "مَدِينَةٌ", "قَرْيَةٌ", "مَزْرَعَةٌ", "مَلْعَبٌ", "مَتْحَفٌ",
        "مُسْتَشْفَى", "مَحَطَّةٌ", "مِينَاءٌ", "مَسْجِدٌ", "مَخْبَزٌ", "مَطَارٌ", "حَدِيقَةُ الْحَيَوَانِ", "مَرْفَأٌ",
        // School concrete items (8)
        "فَصْلٌ", "وَرَقٌ", "مَغْنَاطِيسٌ", "فُرْشَاةٌ", "أَلْوَانٌ", "خَرِيطَةٌ", "حُرُوفٌ", "مُعَلِّمٌ",
        // Toys & Games (8)
        "بَالُونٌ", "هَدِيَّةٌ", "لُغْزٌ", "أُرْجُوحَةٌ", "صَفَّارَةٌ", "قِنَاعٌ", "وِسَامٌ", "قِصَّةٌ",
        // Transport (3)
        "عَرَبَةٌ", "دَرَّاجَةٌ نَارِيَّةٌ", "عَجَلَةٌ",
        // Weather & Times of Day (11)
        "رَبِيعٌ", "صَيْفٌ", "خَرِيفٌ", "شِتَاءٌ", "رَعْدٌ", "ظِلٌّ", "نَسِيمٌ",
        "صَبَاحٌ", "مَسَاءٌ", "لَيْلٌ", "نَهَارٌ",
        // Concrete Family & Community Roles (12)
        "أَبٌ", "أُمٌّ", "وَلَدٌ", "بِنْتٌ", "طِفْلٌ", "رَضِيعٌ",
        "شُرْطِيٌّ", "طَبِيبٌ", "مُهَنْدِسٌ", "رَسَّامٌ", "طَيَّارٌ", "فَلَّاحٌ"
    )

    fun drawExtendedVectorArt(scope: DrawScope, key: String): Boolean {
        if (key !in extendedKeys) return false
        with(scope) {
            when (key) {
                // Fruits & Vegetables
                "مِشْمِشٌ" -> drawApricot()
                "خَسٌّ" -> drawLettuce()
                "بَازِلَّاءُ" -> drawPeasPod()
                "سَبَانِخُ" -> drawSpinachLeaves()
                "كُوسَا" -> drawZucchini()
                "فُجْلٌ" -> drawRadish()
                "نَعْنَاعٌ" -> drawMintSprig()
                "زَيْتُونٌ" -> drawOliveBranch()

                // Food & Drink
                "أَرُزٌّ" -> drawRiceBowl()
                "سُكَّرٌ" -> drawSugarCubes()
                "لَبَنٌ" -> drawYogurtCup()
                "مُرَبًّى" -> drawJamJar()
                "زُبْدَةٌ" -> drawButterBlock()
                "بَسْكَوِيتٌ" -> drawBiscuitCookie()
                "لَحْمٌ" -> drawSteakCut()
                "دَجَاجٌ" -> drawChickenRoast()
                "مُثَلَّجَاتٌ" -> drawIceCreamConeExt()
                "قَهْوَةٌ" -> drawCoffeeCup()
                "زَيْتٌ" -> drawOilBottle()
                "دَقِيقٌ" -> drawFlourSack()

                // Colors & Shapes & Numbers
                "ذَهَبِيٌّ" -> drawMetallicSwatch(GoldBevelLight, GoldBevelMid, AmberDark)
                "فِضِّيٌّ" -> drawMetallicSwatch(Color(0xFFF8FAFC), Color(0xFFCBD5E1), Color(0xFF64748B))
                "سَمَاوِيٌّ" -> drawMetallicSwatch(Color(0xFFE0F2FE), SkyBlue, DeepBlue)
                "خَطٌّ" -> drawLineSegmentArt()
                "نُقْطَةٌ" -> drawDotArt()
                "صِفْرٌ" -> drawNumberRing(0)
                "نِصْفٌ" -> drawHalfCirclePie()
                "مِائَةٌ" -> drawHundredCoin()

                // Clothes
                "حِزَامٌ" -> drawBeltArt()
                "وِشَاحٌ" -> drawScarfArt()
                "قُفَّازٌ" -> drawGloveArt()
                "مَنَامَةٌ" -> drawPajamasArt()
                "زِرٌّ" -> drawButtonArt()
                "جَيْبٌ" -> drawPocketArt()
                "ثِيَابٌ" -> drawClothesHangerArt()

                // Body Parts
                "رَأْسٌ" -> drawHeadProfileArt()
                "وَجْهٌ" -> drawSmilingFaceArt()
                "لِسَانٌ" -> drawTongueArt()
                "سِنٌّ" -> drawHappyToothArt()
                "إِصْبَعٌ" -> drawFingerPointArt()
                "ذِرَاعٌ" -> drawArmFlexArt()
                "رُكْبَةٌ" -> drawKneeJointArt()
                "كَتِفٌ" -> drawShoulderArt()

                // Home & Kitchen
                "سَجَّادَةٌ" -> drawPatternRugArt()
                "مَطْبَخٌ" -> drawKitchenStoveArt()
                "غُرْفَةٌ" -> drawCozyRoomArt()
                "مِلْعَقَةٌ" -> drawSpoonArt()
                "كُوبٌ" -> drawMugCupArt()
                "قِدْرٌ" -> drawCookingPotArt()
                "صَحْنٌ" -> drawDinnerPlateArt()
                "شَوْكَةٌ" -> drawForkArt()
                "بَطَّانِيَّةٌ" -> drawFoldedBlanketArt()
                "أَرِيكَةٌ" -> drawSofaArt()
                "سِتَارٌ" -> drawWindowCurtainsArt()
                "إِبْرِيقٌ" -> drawPitcherJugArt()
                "دَلْوٌ" -> drawBucketArt()
                "حَبْلٌ" -> drawCoiledRopeArt()
                "غِطَاءٌ" -> drawPotLidCoverArt()

                // Nature
                "سَمَاءٌ" -> drawClearSkyArt()
                "ذَهَبٌ" -> drawGoldBarsArt()
                "عُشٌّ" -> drawBirdNestArt()
                "بُحَيْرَةٌ" -> drawLakePondArt()
                "صَخْرَةٌ" -> drawBoulderRockArt()
                "رَمْلٌ" -> drawSandCastleBucketArt()
                "أَرْضٌ" -> drawPlanetEarthArt()
                "بِئْرٌ" -> drawStoneWellArt()

                // Places
                "حَدِيقَةٌ" -> drawParkGardenArt()
                "غَابَةٌ" -> drawPineForestArt()
                "مَدِينَةٌ" -> drawCitySkylineArt()
                "قَرْيَةٌ" -> drawVillageCottagesArt()
                "مَزْرَعَةٌ" -> drawBarnFarmArt()
                "مَلْعَبٌ" -> drawPlaygroundSlideArt()
                "مَتْحَفٌ" -> drawMuseumColumnsArt()
                "مُسْتَشْفَى" -> drawHospitalArt()
                "مَحَطَّةٌ" -> drawTrainStationArt()
                "مِينَاءٌ", "مَرْفَأٌ" -> drawHarborAnchorArt(isPier = key == "مَرْفَأٌ")
                "مَسْجِدٌ" -> drawMosqueDomeArt()
                "مَخْبَزٌ" -> drawBakeryShopArt()
                "مَطَارٌ" -> drawAirportRunwayArt()
                "حَدِيقَةُ الْحَيَوَانِ" -> drawZooGateArt()

                // School
                "فَصْلٌ" -> drawClassroomDesksArt()
                "وَرَقٌ" -> drawPaperSheetsArt()
                "مَغْنَاطِيسٌ" -> drawMagnetArt()
                "فُرْشَاةٌ" -> drawPaintBrushArt()
                "أَلْوَانٌ" -> drawCrayonsBoxArt()
                "خَرِيطَةٌ" -> drawFoldedMapArt()
                "حُرُوفٌ" -> drawAlphabetBlocksArt()
                "مُعَلِّمٌ" -> drawTeacherBoardArt()

                // Toys & Games
                "بَالُونٌ" -> drawBunchBalloonsArt()
                "هَدِيَّةٌ" -> drawGiftBoxArt()
                "لُغْزٌ" -> drawPuzzlePieceArt()
                "أُرْجُوحَةٌ" -> drawSwingSetArt()
                "صَفَّارَةٌ" -> drawWhistleArt()
                "قِنَاعٌ" -> drawCarnivalMaskArt()
                "وِسَامٌ" -> drawRibbonMedalArt()
                "قِصَّةٌ" -> drawOpenStorybookArt()

                // Transport
                "عَرَبَةٌ" -> drawWoodenCartArt()
                "دَرَّاجَةٌ نَارِيَّةٌ" -> drawScooterBikeArt()
                "عَجَلَةٌ" -> drawTireWheelArt()

                // Weather & Seasons
                "رَبِيعٌ" -> drawSpringBlossomArt()
                "صَيْفٌ" -> drawSummerSunBeachArt()
                "خَرِيفٌ" -> drawAutumnLeafArt()
                "شِتَاءٌ" -> drawWinterSnowmanArt()
                "رَعْدٌ" -> drawThunderCloudArt()
                "ظِلٌّ" -> drawTreeShadowArt()
                "نَسِيمٌ" -> drawGentleBreezeArt()
                "صَبَاحٌ" -> drawSunriseArt()
                "مَسَاءٌ" -> drawSunsetArt()
                "لَيْلٌ" -> drawStarryNightArt()
                "نَهَارٌ" -> drawBrightDaySunArt()

                // Concrete Family & Community Roles
                "أَبٌ" -> drawPersonBust(Color(0xFF2563EB), hasMustache = true, hasGlasses = false)
                "أُمٌّ" -> drawPersonBust(VibrantPink, hasHijab = true)
                "وَلَدٌ" -> drawPersonBust(SkyBlue, hasCap = true)
                "بِنْتٌ" -> drawPersonBust(Color(0xFFF472B6), hasBow = true)
                "طِفْلٌ" -> drawPersonBust(WarmOrange, isSmall = true)
                "رَضِيعٌ" -> drawBabyPacifierArt()
                "شُرْطِيٌّ" -> drawPoliceBadgeHatArt()
                "طَبِيبٌ" -> drawStethoscopeArt()
                "مُهَنْدِسٌ" -> drawHardHatArt()
                "رَسَّامٌ" -> drawArtistPaletteArt()
                "طَيَّارٌ" -> drawPilotWingsArt()
                "فَلَّاحٌ" -> drawStrawHatWheatArt()
            }
        }
        return true
    }

    private fun DrawScope.c(): Triple<Float, Float, Float> =
        Triple(size.width * 0.5f, size.height * 0.52f, size.minDimension * 0.36f)

    private fun DrawScope.drawApricot() {
        val (cx, cy, r) = c()
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFDBA74), WarmOrange)), r * 0.82f, Offset(cx, cy))
        drawOval(FreshGreen, Offset(cx + r * 0.05f, cy - r * 0.95f), Size(r * 0.45f, r * 0.25f))
        drawCircle(CardWhite.copy(alpha = 0.4f), r * 0.18f, Offset(cx - r * 0.30f, cy - r * 0.28f))
    }

    private fun DrawScope.drawLettuce() {
        val (cx, cy, r) = c()
        drawCircle(DarkGreen, r * 0.85f, Offset(cx, cy))
        drawCircle(FreshGreen, r * 0.72f, Offset(cx - r * 0.14f, cy - r * 0.10f))
        drawCircle(MeadowHighlight, r * 0.52f, Offset(cx + r * 0.10f, cy - r * 0.08f))
    }

    private fun DrawScope.drawPeasPod() {
        val (cx, cy, r) = c()
        val pod = Path().apply {
            moveTo(cx - r * 0.85f, cy + r * 0.10f)
            quadraticTo(cx, cy - r * 0.60f, cx + r * 0.85f, cy - r * 0.15f)
            quadraticTo(cx, cy + r * 0.65f, cx - r * 0.85f, cy + r * 0.10f)
            close()
        }
        drawPath(pod, DarkGreen)
        drawCircle(MeadowHighlight, r * 0.22f, Offset(cx - r * 0.35f, cy + r * 0.02f))
        drawCircle(MeadowHighlight, r * 0.24f, Offset(cx, cy - r * 0.02f))
        drawCircle(MeadowHighlight, r * 0.22f, Offset(cx + r * 0.35f, cy - r * 0.06f))
    }

    private fun DrawScope.drawSpinachLeaves() {
        val (cx, cy, r) = c()
        drawOval(DarkGreen, Offset(cx - r * 0.68f, cy - r * 0.68f), Size(r * 0.75f, r * 1.05f))
        drawOval(FreshGreen, Offset(cx - r * 0.05f, cy - r * 0.58f), Size(r * 0.72f, r * 1.00f))
        drawLine(MeadowHighlight, Offset(cx + r * 0.3f, cy - r * 0.4f), Offset(cx + r * 0.28f, cy + r * 0.7f), strokeWidth = 4f)
    }

    private fun DrawScope.drawZucchini() {
        val (cx, cy, r) = c()
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(DarkGreen, FreshGreen)),
            topLeft = Offset(cx - r * 0.85f, cy - r * 0.28f),
            size = Size(r * 1.65f, r * 0.56f),
            cornerRadius = CornerRadius(r * 0.28f)
        )
        drawRoundRect(Color(0xFF65A30D), Offset(cx + r * 0.72f, cy - r * 0.12f), Size(r * 0.24f, r * 0.24f), CornerRadius(6f))
    }

    private fun DrawScope.drawRadish() {
        val (cx, cy, r) = c()
        drawOval(FreshGreen, Offset(cx - r * 0.30f, cy - r * 0.95f), Size(r * 0.28f, r * 0.48f))
        drawOval(FreshGreen, Offset(cx + r * 0.02f, cy - r * 0.95f), Size(r * 0.28f, r * 0.48f))
        drawCircle(Color(0xFFBE123C), r * 0.56f, Offset(cx, cy + r * 0.12f))
        drawCircle(CardWhite.copy(alpha = 0.85f), r * 0.26f, Offset(cx, cy + r * 0.48f))
    }

    private fun DrawScope.drawMintSprig() {
        val (cx, cy, r) = c()
        drawLine(DarkGreen, Offset(cx, cy + r * 0.8f), Offset(cx, cy - r * 0.6f), strokeWidth = 5f, cap = StrokeCap.Round)
        drawOval(FreshGreen, Offset(cx - r * 0.65f, cy - r * 0.35f), Size(r * 0.60f, r * 0.40f))
        drawOval(MeadowHighlight, Offset(cx + r * 0.05f, cy - r * 0.55f), Size(r * 0.60f, r * 0.40f))
        drawOval(FreshGreen, Offset(cx - r * 0.25f, cy - r * 0.88f), Size(r * 0.50f, r * 0.40f))
    }

    private fun DrawScope.drawOliveBranch() {
        val (cx, cy, r) = c()
        drawLine(WoodPlaqueBottom, Offset(cx - r * 0.7f, cy + r * 0.4f), Offset(cx + r * 0.7f, cy - r * 0.4f), strokeWidth = 5f, cap = StrokeCap.Round)
        drawOval(Color(0xFF365314), Offset(cx - r * 0.38f, cy + r * 0.05f), Size(r * 0.38f, r * 0.52f))
        drawOval(Color(0xFF4D7C0F), Offset(cx + r * 0.08f, cy - r * 0.38f), Size(r * 0.38f, r * 0.52f))
    }

    private fun DrawScope.drawRiceBowl() {
        val (cx, cy, r) = c()
        drawCircle(CardWhite, r * 0.68f, Offset(cx, cy - r * 0.06f))
        drawArc(DeepBlue, 0f, 180f, true, Offset(cx - r * 0.82f, cy - r * 0.62f), Size(r * 1.64f, r * 1.38f))
    }

    private fun DrawScope.drawSugarCubes() {
        val (cx, cy, r) = c()
        listOf(Offset(cx - r * 0.52f, cy), Offset(cx + r * 0.06f, cy), Offset(cx - r * 0.22f, cy - r * 0.52f)).forEach { p ->
            drawRoundRect(CardWhite, p, Size(r * 0.52f, r * 0.52f), CornerRadius(8f))
            drawRoundRect(SkyBlueLight, p, Size(r * 0.52f, r * 0.52f), CornerRadius(8f), style = Stroke(3f))
        }
    }

    private fun DrawScope.drawYogurtCup() {
        val (cx, cy, r) = c()
        val cup = Path().apply {
            moveTo(cx - r * 0.64f, cy - r * 0.36f)
            lineTo(cx + r * 0.64f, cy - r * 0.36f)
            lineTo(cx + r * 0.48f, cy + r * 0.68f)
            lineTo(cx - r * 0.48f, cy + r * 0.68f)
            close()
        }
        drawPath(cup, SkyBlueLight)
        drawRoundRect(CardWhite, Offset(cx - r * 0.70f, cy - r * 0.52f), Size(r * 1.40f, r * 0.20f), CornerRadius(8f))
    }

    private fun DrawScope.drawJamJar() {
        val (cx, cy, r) = c()
        drawRoundRect(CheerfulRed, Offset(cx - r * 0.56f, cy - r * 0.42f), Size(r * 1.12f, r * 1.18f), CornerRadius(18f))
        drawRoundRect(ButtonGoldTop, Offset(cx - r * 0.48f, cy - r * 0.66f), Size(r * 0.96f, r * 0.26f), CornerRadius(8f))
        drawCircle(CardWhite, r * 0.24f, Offset(cx, cy + r * 0.15f))
    }

    private fun DrawScope.drawButterBlock() {
        val (cx, cy, r) = c()
        drawRoundRect(Color(0xFFFEF08A), Offset(cx - r * 0.78f, cy - r * 0.24f), Size(r * 1.56f, r * 0.68f), CornerRadius(12f))
        drawRoundRect(GoldenYellow, Offset(cx - r * 0.78f, cy + r * 0.14f), Size(r * 1.56f, r * 0.30f), CornerRadius(8f))
    }

    private fun DrawScope.drawBiscuitCookie() {
        val (cx, cy, r) = c()
        drawCircle(Color(0xFFD97706), r * 0.78f, Offset(cx, cy))
        drawCircle(Color(0xFFF59E0B), r * 0.68f, Offset(cx, cy))
        listOf(Offset(-0.28f, -0.22f), Offset(0.24f, -0.18f), Offset(-0.12f, 0.24f), Offset(0.30f, 0.26f)).forEach { (dx, dy) ->
            drawCircle(WoodPlaqueShadow, r * 0.10f, Offset(cx + r * dx, cy + r * dy))
        }
    }

    private fun DrawScope.drawSteakCut() {
        val (cx, cy, r) = c()
        drawOval(Color(0xFF991B1B), Offset(cx - r * 0.82f, cy - r * 0.48f), Size(r * 1.64f, r * 0.96f))
        drawOval(Color(0xFFDC2626), Offset(cx - r * 0.68f, cy - r * 0.36f), Size(r * 1.36f, r * 0.72f))
        drawCircle(CardWhite, r * 0.16f, Offset(cx - r * 0.30f, cy))
    }

    private fun DrawScope.drawChickenRoast() {
        val (cx, cy, r) = c()
        drawOval(WarmOrange, Offset(cx - r * 0.70f, cy - r * 0.44f), Size(r * 1.15f, r * 0.88f))
        drawRoundRect(CardWhite, Offset(cx + r * 0.32f, cy - r * 0.12f), Size(r * 0.56f, r * 0.24f), CornerRadius(8f))
    }

    private fun DrawScope.drawIceCreamConeExt() {
        val (cx, cy, r) = c()
        val cone = Path().apply {
            moveTo(cx - r * 0.44f, cy - r * 0.04f)
            lineTo(cx + r * 0.44f, cy - r * 0.04f)
            lineTo(cx, cy + r * 0.92f)
            close()
        }
        drawPath(cone, Color(0xFFD97706))
        drawCircle(VibrantPink, r * 0.44f, Offset(cx, cy - r * 0.30f))
        drawCircle(CardWhite, r * 0.34f, Offset(cx, cy - r * 0.62f))
        drawCircle(CheerfulRed, r * 0.12f, Offset(cx, cy - r * 0.92f))
    }

    private fun DrawScope.drawCoffeeCup() {
        val (cx, cy, r) = c()
        drawCircle(WoodPlaqueShadow, r * 0.46f, Offset(cx + r * 0.58f, cy), style = Stroke(r * 0.16f))
        drawRoundRect(WoodPlaqueTop, Offset(cx - r * 0.62f, cy - r * 0.42f), Size(r * 1.16f, r * 0.96f), CornerRadius(18f))
        drawOval(WoodPlaqueShadow, Offset(cx - r * 0.54f, cy - r * 0.48f), Size(r * 1.00f, r * 0.22f))
    }

    private fun DrawScope.drawOilBottle() {
        val (cx, cy, r) = c()
        drawRoundRect(GoldenYellow, Offset(cx - r * 0.46f, cy - r * 0.20f), Size(r * 0.92f, r * 1.00f), CornerRadius(16f))
        drawRoundRect(AmberDark, Offset(cx - r * 0.18f, cy - r * 0.78f), Size(r * 0.36f, r * 0.62f), CornerRadius(6f))
        drawRoundRect(CheerfulRed, Offset(cx - r * 0.22f, cy - r * 0.92f), Size(r * 0.44f, r * 0.18f), CornerRadius(4f))
    }

    private fun DrawScope.drawFlourSack() {
        val (cx, cy, r) = c()
        drawRoundRect(Color(0xFFFEF3C7), Offset(cx - r * 0.58f, cy - r * 0.36f), Size(r * 1.16f, r * 1.14f), CornerRadius(24f))
        drawRoundRect(WoodPlaqueTop, Offset(cx - r * 0.32f, cy - r * 0.46f), Size(r * 0.64f, r * 0.16f), CornerRadius(6f))
        drawCircle(AmberDark, r * 0.22f, Offset(cx, cy + r * 0.18f))
    }

    private fun DrawScope.drawMetallicSwatch(top: Color, mid: Color, edge: Color) {
        val (cx, cy, r) = c()
        drawCircle(Brush.radialGradient(listOf(top, mid, edge)), r * 0.86f, Offset(cx, cy))
        drawCircle(CardWhite.copy(alpha = 0.65f), r * 0.22f, Offset(cx - r * 0.30f, cy - r * 0.30f))
    }

    private fun DrawScope.drawLineSegmentArt() {
        val (cx, cy, r) = c()
        drawLine(DeepBlue, Offset(cx - r * 0.85f, cy + r * 0.35f), Offset(cx + r * 0.85f, cy - r * 0.35f), strokeWidth = 14f, cap = StrokeCap.Round)
        drawCircle(WarmOrange, r * 0.16f, Offset(cx - r * 0.85f, cy + r * 0.35f))
        drawCircle(WarmOrange, r * 0.16f, Offset(cx + r * 0.85f, cy - r * 0.35f))
    }

    private fun DrawScope.drawDotArt() {
        val (cx, cy, r) = c()
        drawCircle(DeepPurple.copy(alpha = 0.18f), r * 0.72f, Offset(cx, cy))
        drawCircle(DeepPurple, r * 0.40f, Offset(cx, cy))
    }

    private fun DrawScope.drawNumberRing(num: Int) {
        val (cx, cy, r) = c()
        drawCircle(SkyBlueLight, r * 0.78f, Offset(cx, cy))
        drawCircle(DeepBlue, r * 0.52f, Offset(cx, cy), style = Stroke(r * 0.22f))
        if (num == 0) drawCircle(CardWhite, r * 0.26f, Offset(cx, cy))
    }

    private fun DrawScope.drawHalfCirclePie() {
        val (cx, cy, r) = c()
        drawCircle(SkyBlueLight.copy(alpha = 0.35f), r * 0.76f, Offset(cx, cy), style = Stroke(3f))
        drawArc(WarmOrange, 90f, 180f, true, Offset(cx - r * 0.76f, cy - r * 0.76f), Size(r * 1.52f, r * 1.52f))
    }

    private fun DrawScope.drawHundredCoin() {
        val (cx, cy, r) = c()
        drawCircle(Brush.radialGradient(listOf(GoldBevelLight, GoldBevelMid)), r * 0.84f, Offset(cx, cy))
        drawCircle(AmberDark, r * 0.66f, Offset(cx, cy), style = Stroke(4f))
        drawCircle(CardWhite, r * 0.26f, Offset(cx + r * 0.18f, cy))
        drawCircle(CardWhite, r * 0.14f, Offset(cx - r * 0.24f, cy))
    }

    private fun DrawScope.drawBeltArt() {
        val (cx, cy, r) = c()
        drawRoundRect(WoodPlaqueShadow, Offset(cx - r * 0.88f, cy - r * 0.26f), Size(r * 1.76f, r * 0.52f), CornerRadius(10f))
        drawRoundRect(GoldBevelMid, Offset(cx - r * 0.22f, cy - r * 0.34f), Size(r * 0.44f, r * 0.68f), CornerRadius(8f), style = Stroke(6f))
    }

    private fun DrawScope.drawScarfArt() {
        val (cx, cy, r) = c()
        drawRoundRect(CheerfulRed, Offset(cx - r * 0.68f, cy - r * 0.44f), Size(r * 1.36f, r * 0.44f), CornerRadius(14f))
        drawRoundRect(WarmOrange, Offset(cx + r * 0.14f, cy - r * 0.14f), Size(r * 0.38f, r * 0.86f), CornerRadius(10f))
    }

    private fun DrawScope.drawGloveArt() {
        val (cx, cy, r) = c()
        drawRoundRect(DeepPurple, Offset(cx - r * 0.44f, cy - r * 0.58f), Size(r * 0.82f, r * 1.18f), CornerRadius(24f))
        drawRoundRect(DeepPurple, Offset(cx - r * 0.72f, cy - r * 0.06f), Size(r * 0.44f, r * 0.34f), CornerRadius(12f))
        drawRoundRect(GoldBevelMid, Offset(cx - r * 0.48f, cy + r * 0.44f), Size(r * 0.90f, r * 0.22f), CornerRadius(6f))
    }

    private fun DrawScope.drawPajamasArt() {
        val (cx, cy, r) = c()
        drawRoundRect(SkyBlue, Offset(cx - r * 0.62f, cy - r * 0.64f), Size(r * 1.24f, r * 0.74f), CornerRadius(14f))
        drawRoundRect(DeepBlue, Offset(cx - r * 0.50f, cy + r * 0.14f), Size(r * 0.42f, r * 0.64f), CornerRadius(8f))
        drawRoundRect(DeepBlue, Offset(cx + r * 0.08f, cy + r * 0.14f), Size(r * 0.42f, r * 0.64f), CornerRadius(8f))
        drawCircle(GoldenYellow, r * 0.14f, Offset(cx, cy - r * 0.28f))
    }

    private fun DrawScope.drawButtonArt() {
        val (cx, cy, r) = c()
        drawCircle(VibrantPink, r * 0.78f, Offset(cx, cy))
        drawCircle(CardWhite, r * 0.60f, Offset(cx, cy), style = Stroke(3f))
        listOf(Offset(-0.2f, -0.2f), Offset(0.2f, -0.2f), Offset(-0.2f, 0.2f), Offset(0.2f, 0.2f)).forEach { (dx, dy) ->
            drawCircle(CardWhite, r * 0.10f, Offset(cx + r * dx, cy + r * dy))
        }
    }

    private fun DrawScope.drawPocketArt() {
        val (cx, cy, r) = c()
        val p = Path().apply {
            moveTo(cx - r * 0.58f, cy - r * 0.58f)
            lineTo(cx + r * 0.58f, cy - r * 0.58f)
            lineTo(cx + r * 0.58f, cy + r * 0.22f)
            lineTo(cx, cy + r * 0.68f)
            lineTo(cx - r * 0.58f, cy + r * 0.22f)
            close()
        }
        drawPath(p, DeepBlue)
        drawPath(p, SkyBlueLight, style = Stroke(3.5f))
    }

    private fun DrawScope.drawClothesHangerArt() {
        val (cx, cy, r) = c()
        drawArc(AmberDark, 180f, 240f, false, Offset(cx - r * 0.14f, cy - r * 0.68f), Size(r * 0.28f, r * 0.28f), style = Stroke(4f))
        val hanger = Path().apply {
            moveTo(cx, cy - r * 0.40f)
            lineTo(cx + r * 0.84f, cy + r * 0.14f)
            lineTo(cx - r * 0.84f, cy + r * 0.14f)
            close()
        }
        drawPath(hanger, WoodPlaqueTop, style = Stroke(6f, join = StrokeJoin.Round))
        drawRoundRect(FreshGreen, Offset(cx - r * 0.52f, cy + r * 0.14f), Size(r * 1.04f, r * 0.56f), CornerRadius(8f))
    }

    private fun DrawScope.drawHeadProfileArt() {
        val (cx, cy, r) = c()
        drawCircle(Color(0xFFFDE68A), r * 0.68f, Offset(cx, cy))
        drawArc(WoodPlaqueShadow, 190f, 160f, true, Offset(cx - r * 0.70f, cy - r * 0.72f), Size(r * 1.40f, r * 0.86f))
    }

    private fun DrawScope.drawSmilingFaceArt() {
        val (cx, cy, r) = c()
        drawCircle(GoldenYellow, r * 0.76f, Offset(cx, cy))
        drawCircle(TextDark, r * 0.10f, Offset(cx - r * 0.28f, cy - r * 0.18f))
        drawCircle(TextDark, r * 0.10f, Offset(cx + r * 0.28f, cy - r * 0.18f))
        drawArc(CheerfulRed, 15f, 150f, false, Offset(cx - r * 0.36f, cy - r * 0.08f), Size(r * 0.72f, r * 0.54f), style = Stroke(5f, cap = StrokeCap.Round))
    }

    private fun DrawScope.drawTongueArt() {
        val (cx, cy, r) = c()
        drawRoundRect(Color(0xFFF43F5E), Offset(cx - r * 0.44f, cy - r * 0.44f), Size(r * 0.88f, r * 1.06f), CornerRadius(r * 0.44f))
        drawLine(Color(0xFFBE123C), Offset(cx, cy - r * 0.32f), Offset(cx, cy + r * 0.32f), strokeWidth = 4f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawHappyToothArt() {
        val (cx, cy, r) = c()
        drawRoundRect(CardWhite, Offset(cx - r * 0.54f, cy - r * 0.62f), Size(r * 1.08f, r * 0.88f), CornerRadius(24f))
        drawRoundRect(CardWhite, Offset(cx - r * 0.46f, cy + r * 0.08f), Size(r * 0.36f, r * 0.64f), CornerRadius(14f))
        drawRoundRect(CardWhite, Offset(cx + r * 0.10f, cy + r * 0.08f), Size(r * 0.36f, r * 0.64f), CornerRadius(14f))
        drawCircle(SkyBlue, r * 0.10f, Offset(cx - r * 0.22f, cy - r * 0.22f))
        drawCircle(SkyBlue, r * 0.10f, Offset(cx + r * 0.22f, cy - r * 0.22f))
    }

    private fun DrawScope.drawFingerPointArt() {
        val (cx, cy, r) = c()
        drawRoundRect(Color(0xFFFDBA74), Offset(cx - r * 0.20f, cy - r * 0.82f), Size(r * 0.40f, r * 1.48f), CornerRadius(18f))
        drawCircle(Color(0xFFFED7AA), r * 0.14f, Offset(cx, cy - r * 0.64f))
    }

    private fun DrawScope.drawArmFlexArt() {
        val (cx, cy, r) = c()
        val arm = Path().apply {
            moveTo(cx - r * 0.65f, cy + r * 0.45f)
            lineTo(cx + r * 0.28f, cy + r * 0.45f)
            lineTo(cx + r * 0.56f, cy - r * 0.55f)
        }
        drawPath(arm, Color(0xFFFDBA74), style = Stroke(r * 0.38f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    private fun DrawScope.drawKneeJointArt() {
        val (cx, cy, r) = c()
        drawLine(SkyBlue, Offset(cx - r * 0.30f, cy - r * 0.68f), Offset(cx + r * 0.22f, cy), strokeWidth = r * 0.36f, cap = StrokeCap.Round)
        drawLine(DeepBlue, Offset(cx + r * 0.22f, cy), Offset(cx - r * 0.24f, cy + r * 0.68f), strokeWidth = r * 0.34f, cap = StrokeCap.Round)
        drawCircle(GoldenYellow, r * 0.22f, Offset(cx + r * 0.22f, cy))
    }

    private fun DrawScope.drawShoulderArt() {
        val (cx, cy, r) = c()
        drawRoundRect(FreshGreen, Offset(cx - r * 0.68f, cy - r * 0.12f), Size(r * 1.36f, r * 0.82f), CornerRadius(28f))
        drawCircle(Color(0xFFFDBA74), r * 0.34f, Offset(cx, cy - r * 0.48f))
    }

    private fun DrawScope.drawPatternRugArt() {
        val (cx, cy, r) = c()
        drawRoundRect(CheerfulRed, Offset(cx - r * 0.80f, cy - r * 0.54f), Size(r * 1.60f, r * 1.08f), CornerRadius(12f))
        drawRoundRect(GoldBevelMid, Offset(cx - r * 0.60f, cy - r * 0.36f), Size(r * 1.20f, r * 0.72f), CornerRadius(8f), style = Stroke(5f))
        drawCircle(DeepBlue, r * 0.24f, Offset(cx, cy))
    }

    private fun DrawScope.drawKitchenStoveArt() {
        val (cx, cy, r) = c()
        drawRoundRect(Color(0xFFE2E8F0), Offset(cx - r * 0.68f, cy - r * 0.54f), Size(r * 1.36f, r * 1.22f), CornerRadius(12f))
        drawRoundRect(TextDark, Offset(cx - r * 0.44f, cy - r * 0.06f), Size(r * 0.88f, r * 0.56f), CornerRadius(8f))
        drawCircle(WarmOrange, r * 0.14f, Offset(cx - r * 0.32f, cy - r * 0.34f))
        drawCircle(WarmOrange, r * 0.14f, Offset(cx + r * 0.32f, cy - r * 0.34f))
    }

    private fun DrawScope.drawCozyRoomArt() {
        val (cx, cy, r) = c()
        drawRoundRect(MintLight, Offset(cx - r * 0.78f, cy - r * 0.62f), Size(r * 1.56f, r * 1.24f), CornerRadius(12f))
        drawRoundRect(SkyBlue, Offset(cx - r * 0.24f, cy - r * 0.44f), Size(r * 0.48f, r * 0.42f), CornerRadius(6f))
        drawRoundRect(WarmOrange, Offset(cx - r * 0.58f, cy + r * 0.14f), Size(r * 1.16f, r * 0.36f), CornerRadius(8f))
    }

    private fun DrawScope.drawSpoonArt() {
        val (cx, cy, r) = c()
        drawLine(Color(0xFF94A3B8), Offset(cx, cy - r * 0.10f), Offset(cx, cy + r * 0.84f), strokeWidth = 10f, cap = StrokeCap.Round)
        drawOval(Color(0xFFCBD5E1), Offset(cx - r * 0.30f, cy - r * 0.84f), Size(r * 0.60f, r * 0.78f))
    }

    private fun DrawScope.drawMugCupArt() {
        val (cx, cy, r) = c()
        drawCircle(DeepPurple, r * 0.34f, Offset(cx + r * 0.52f, cy), style = Stroke(8f))
        drawRoundRect(DeepPurple, Offset(cx - r * 0.54f, cy - r * 0.46f), Size(r * 1.00f, r * 1.02f), CornerRadius(16f))
        drawCircle(CardWhite, r * 0.16f, Offset(cx - r * 0.04f, cy))
    }

    private fun DrawScope.drawCookingPotArt() {
        val (cx, cy, r) = c()
        drawRoundRect(Color(0xFF475569), Offset(cx - r * 0.70f, cy - r * 0.28f), Size(r * 1.40f, r * 0.92f), CornerRadius(16f))
        drawRoundRect(Color(0xFF64748B), Offset(cx - r * 0.78f, cy - r * 0.46f), Size(r * 1.56f, r * 0.20f), CornerRadius(8f))
        drawCircle(CheerfulRed, r * 0.14f, Offset(cx, cy - r * 0.56f))
    }

    private fun DrawScope.drawDinnerPlateArt() {
        val (cx, cy, r) = c()
        drawCircle(CardWhite, r * 0.84f, Offset(cx, cy))
        drawCircle(SkyBlue, r * 0.84f, Offset(cx, cy), style = Stroke(5f))
        drawCircle(SkyBlueLight, r * 0.52f, Offset(cx, cy), style = Stroke(3f))
    }

    private fun DrawScope.drawForkArt() {
        val (cx, cy, r) = c()
        drawLine(Color(0xFF94A3B8), Offset(cx, cy - r * 0.08f), Offset(cx, cy + r * 0.86f), strokeWidth = 10f, cap = StrokeCap.Round)
        drawRoundRect(Color(0xFFCBD5E1), Offset(cx - r * 0.34f, cy - r * 0.28f), Size(r * 0.68f, r * 0.28f), CornerRadius(6f))
        listOf(-0.24f, 0f, 0.24f).forEach { dx ->
            drawLine(Color(0xFF94A3B8), Offset(cx + r * dx, cy - r * 0.84f), Offset(cx + r * dx, cy - r * 0.24f), strokeWidth = 6f, cap = StrokeCap.Round)
        }
    }

    private fun DrawScope.drawFoldedBlanketArt() {
        val (cx, cy, r) = c()
        drawRoundRect(VibrantPink, Offset(cx - r * 0.76f, cy - r * 0.44f), Size(r * 1.52f, r * 0.88f), CornerRadius(20f))
        drawLine(CardWhite, Offset(cx - r * 0.66f, cy), Offset(cx + r * 0.66f, cy), strokeWidth = 6f)
    }

    private fun DrawScope.drawSofaArt() {
        val (cx, cy, r) = c()
        drawRoundRect(WarmOrange, Offset(cx - r * 0.76f, cy - r * 0.44f), Size(r * 1.52f, r * 0.68f), CornerRadius(18f))
        drawRoundRect(Color(0xFFEA580C), Offset(cx - r * 0.86f, cy - r * 0.10f), Size(r * 1.72f, r * 0.56f), CornerRadius(16f))
    }

    private fun DrawScope.drawWindowCurtainsArt() {
        val (cx, cy, r) = c()
        drawRoundRect(SkyBlueLight, Offset(cx - r * 0.68f, cy - r * 0.62f), Size(r * 1.36f, r * 1.24f), CornerRadius(8f))
        drawRoundRect(DeepPurple, Offset(cx - r * 0.74f, cy - r * 0.68f), Size(r * 0.48f, r * 1.36f), CornerRadius(8f))
        drawRoundRect(DeepPurple, Offset(cx + r * 0.26f, cy - r * 0.68f), Size(r * 0.48f, r * 1.36f), CornerRadius(8f))
    }

    private fun DrawScope.drawPitcherJugArt() {
        val (cx, cy, r) = c()
        drawCircle(SkyBlue, r * 0.36f, Offset(cx + r * 0.44f, cy), style = Stroke(7f))
        drawOval(DeepBlue, Offset(cx - r * 0.48f, cy - r * 0.40f), Size(r * 0.96f, r * 1.18f))
        drawRoundRect(SkyBlue, Offset(cx - r * 0.28f, cy - r * 0.74f), Size(r * 0.56f, r * 0.42f), CornerRadius(6f))
    }

    private fun DrawScope.drawBucketArt() {
        val (cx, cy, r) = c()
        drawArc(Color(0xFF475569), 180f, 180f, false, Offset(cx - r * 0.56f, cy - r * 0.84f), Size(r * 1.12f, r * 0.76f), style = Stroke(5f))
        val p = Path().apply {
            moveTo(cx - r * 0.62f, cy - r * 0.44f)
            lineTo(cx + r * 0.62f, cy - r * 0.44f)
            lineTo(cx + r * 0.46f, cy + r * 0.68f)
            lineTo(cx - r * 0.46f, cy + r * 0.68f)
            close()
        }
        drawPath(p, CheerfulRed)
    }

    private fun DrawScope.drawCoiledRopeArt() {
        val (cx, cy, r) = c()
        listOf(-0.24f, 0f, 0.24f).forEach { dy ->
            drawOval(WoodPlaqueTop, Offset(cx - r * 0.70f, cy + r * (dy - 0.16f)), Size(r * 1.40f, r * 0.36f), style = Stroke(10f))
        }
    }

    private fun DrawScope.drawPotLidCoverArt() {
        val (cx, cy, r) = c()
        drawArc(Color(0xFF94A3B8), 180f, 180f, true, Offset(cx - r * 0.82f, cy - r * 0.36f), Size(r * 1.64f, r * 1.10f))
        drawCircle(WoodPlaqueBottom, r * 0.16f, Offset(cx, cy - r * 0.44f))
    }

    private fun DrawScope.drawClearSkyArt() {
        val (cx, cy, r) = c()
        drawCircle(Brush.radialGradient(listOf(SkyBlueLight, SkyBlue)), r * 0.84f, Offset(cx, cy))
        drawCircle(CardWhite, r * 0.26f, Offset(cx - r * 0.24f, cy + r * 0.12f))
        drawCircle(CardWhite, r * 0.30f, Offset(cx + r * 0.06f, cy))
    }

    private fun DrawScope.drawGoldBarsArt() {
        val (cx, cy, r) = c()
        drawRoundRect(GoldBevelMid, Offset(cx - r * 0.74f, cy + r * 0.04f), Size(r * 0.92f, r * 0.42f), CornerRadius(8f))
        drawRoundRect(GoldBevelLight, Offset(cx - r * 0.18f, cy - r * 0.42f), Size(r * 0.92f, r * 0.42f), CornerRadius(8f))
    }

    private fun DrawScope.drawBirdNestArt() {
        val (cx, cy, r) = c()
        drawOval(WoodPlaqueBottom, Offset(cx - r * 0.76f, cy - r * 0.10f), Size(r * 1.52f, r * 0.78f))
        drawOval(SkyBlueLight, Offset(cx - r * 0.32f, cy - r * 0.30f), Size(r * 0.28f, r * 0.36f))
        drawOval(SkyBlueLight, Offset(cx + r * 0.04f, cy - r * 0.28f), Size(r * 0.28f, r * 0.36f))
    }

    private fun DrawScope.drawLakePondArt() {
        val (cx, cy, r) = c()
        drawOval(MeadowHighlight, Offset(cx - r * 0.90f, cy - r * 0.56f), Size(r * 1.80f, r * 1.12f))
        drawOval(SkyBlue, Offset(cx - r * 0.66f, cy - r * 0.36f), Size(r * 1.32f, r * 0.72f))
    }

    private fun DrawScope.drawBoulderRockArt() {
        val (cx, cy, r) = c()
        val rock = Path().apply {
            moveTo(cx - r * 0.80f, cy + r * 0.54f)
            lineTo(cx - r * 0.56f, cy - r * 0.36f)
            lineTo(cx + r * 0.12f, cy - r * 0.62f)
            lineTo(cx + r * 0.80f, cy + r * 0.12f)
            lineTo(cx + r * 0.66f, cy + r * 0.54f)
            close()
        }
        drawPath(rock, Brush.verticalGradient(listOf(Color(0xFF94A3B8), Color(0xFF64748B))))
    }

    private fun DrawScope.drawSandCastleBucketArt() {
        val (cx, cy, r) = c()
        drawOval(Color(0xFFFDE68A), Offset(cx - r * 0.86f, cy + r * 0.08f), Size(r * 1.72f, r * 0.62f))
        drawRoundRect(Color(0xFFF59E0B), Offset(cx - r * 0.44f, cy - r * 0.46f), Size(r * 0.88f, r * 0.74f), CornerRadius(8f))
    }

    private fun DrawScope.drawPlanetEarthArt() {
        val (cx, cy, r) = c()
        drawCircle(DeepBlue, r * 0.80f, Offset(cx, cy))
        drawCircle(FreshGreen, r * 0.32f, Offset(cx - r * 0.24f, cy - r * 0.18f))
        drawCircle(FreshGreen, r * 0.28f, Offset(cx + r * 0.28f, cy + r * 0.18f))
    }

    private fun DrawScope.drawStoneWellArt() {
        val (cx, cy, r) = c()
        drawRoundRect(Color(0xFF94A3B8), Offset(cx - r * 0.58f, cy + r * 0.06f), Size(r * 1.16f, r * 0.66f), CornerRadius(8f))
        drawLine(WoodPlaqueShadow, Offset(cx - r * 0.48f, cy - r * 0.54f), Offset(cx - r * 0.48f, cy + r * 0.06f), strokeWidth = 6f)
        drawLine(WoodPlaqueShadow, Offset(cx + r * 0.48f, cy - r * 0.54f), Offset(cx + r * 0.48f, cy + r * 0.06f), strokeWidth = 6f)
        val roof = Path().apply {
            moveTo(cx - r * 0.72f, cy - r * 0.44f)
            lineTo(cx, cy - r * 0.84f)
            lineTo(cx + r * 0.72f, cy - r * 0.44f)
            close()
        }
        drawPath(roof, CheerfulRed)
    }

    private fun DrawScope.drawParkGardenArt() {
        val (cx, cy, r) = c()
        drawOval(MeadowHighlight, Offset(cx - r * 0.86f, cy + r * 0.10f), Size(r * 1.72f, r * 0.62f))
        drawRoundRect(WoodPlaqueBottom, Offset(cx - r * 0.10f, cy - r * 0.18f), Size(r * 0.20f, r * 0.46f), CornerRadius(4f))
        drawCircle(FreshGreen, r * 0.42f, Offset(cx, cy - r * 0.42f))
        drawCircle(VibrantPink, r * 0.12f, Offset(cx - r * 0.46f, cy + r * 0.28f))
        drawCircle(GoldenYellow, r * 0.12f, Offset(cx + r * 0.46f, cy + r * 0.28f))
    }

    private fun DrawScope.drawPineForestArt() {
        val (cx, cy, r) = c()
        listOf(-0.36f, 0.36f, 0f).forEachIndexed { idx, dx ->
            val topY = if (idx == 2) -0.78f else -0.58f
            val tree = Path().apply {
                moveTo(cx + r * (dx - 0.36f), cy + r * 0.42f)
                lineTo(cx + r * dx, cy + r * topY)
                lineTo(cx + r * (dx + 0.36f), cy + r * 0.42f)
                close()
            }
            drawPath(tree, if (idx == 2) FreshGreen else DarkGreen)
        }
    }

    private fun DrawScope.drawCitySkylineArt() {
        val (cx, cy, r) = c()
        drawRoundRect(SkyBlue, Offset(cx - r * 0.76f, cy - r * 0.36f), Size(r * 0.46f, r * 0.96f), CornerRadius(6f))
        drawRoundRect(DeepBlue, Offset(cx - r * 0.24f, cy - r * 0.74f), Size(r * 0.50f, r * 1.34f), CornerRadius(6f))
        drawRoundRect(DeepPurple, Offset(cx + r * 0.32f, cy - r * 0.48f), Size(r * 0.44f, r * 1.08f), CornerRadius(6f))
    }

    private fun DrawScope.drawVillageCottagesArt() {
        val (cx, cy, r) = c()
        drawRoundRect(Color(0xFFFEF3C7), Offset(cx - r * 0.66f, cy - r * 0.06f), Size(r * 0.74f, r * 0.64f), CornerRadius(6f))
        val roof = Path().apply {
            moveTo(cx - r * 0.74f, cy - r * 0.06f)
            lineTo(cx - r * 0.29f, cy - r * 0.52f)
            lineTo(cx + r * 0.16f, cy - r * 0.06f)
            close()
        }
        drawPath(roof, WarmOrange)
        drawCircle(FreshGreen, r * 0.34f, Offset(cx + r * 0.52f, cy + r * 0.10f))
    }

    private fun DrawScope.drawBarnFarmArt() {
        val (cx, cy, r) = c()
        drawRoundRect(CheerfulRed, Offset(cx - r * 0.64f, cy - r * 0.18f), Size(r * 1.28f, r * 0.82f), CornerRadius(8f))
        val roof = Path().apply {
            moveTo(cx - r * 0.76f, cy - r * 0.18f)
            lineTo(cx, cy - r * 0.74f)
            lineTo(cx + r * 0.76f, cy - r * 0.18f)
            close()
        }
        drawPath(roof, Color(0xFF991B1B))
        drawRoundRect(CardWhite, Offset(cx - r * 0.26f, cy + r * 0.08f), Size(r * 0.52f, r * 0.56f), CornerRadius(4f))
    }

    private fun DrawScope.drawPlaygroundSlideArt() {
        val (cx, cy, r) = c()
        drawLine(DeepBlue, Offset(cx - r * 0.56f, cy - r * 0.60f), Offset(cx - r * 0.56f, cy + r * 0.64f), strokeWidth = 7f)
        drawLine(WarmOrange, Offset(cx - r * 0.50f, cy - r * 0.50f), Offset(cx + r * 0.68f, cy + r * 0.60f), strokeWidth = 14f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawMuseumColumnsArt() {
        val (cx, cy, r) = c()
        val pediment = Path().apply {
            moveTo(cx - r * 0.82f, cy - r * 0.24f)
            lineTo(cx, cy - r * 0.74f)
            lineTo(cx + r * 0.82f, cy - r * 0.24f)
            close()
        }
        drawPath(pediment, Color(0xFFE2E8F0))
        listOf(-0.52f, 0f, 0.52f).forEach { dx ->
            drawRoundRect(CardWhite, Offset(cx + r * (dx - 0.10f), cy - r * 0.24f), Size(r * 0.20f, r * 0.74f), CornerRadius(4f))
        }
        drawRoundRect(Color(0xFFCBD5E1), Offset(cx - r * 0.84f, cy + r * 0.48f), Size(r * 1.68f, r * 0.20f), CornerRadius(4f))
    }

    private fun DrawScope.drawHospitalArt() {
        val (cx, cy, r) = c()
        drawRoundRect(CardWhite, Offset(cx - r * 0.66f, cy - r * 0.58f), Size(r * 1.32f, r * 1.24f), CornerRadius(12f))
        drawRoundRect(SkyBlueLight, Offset(cx - r * 0.66f, cy - r * 0.58f), Size(r * 1.32f, r * 1.24f), CornerRadius(12f), style = Stroke(4f))
        drawRoundRect(CheerfulRed, Offset(cx - r * 0.12f, cy - r * 0.34f), Size(r * 0.24f, r * 0.72f), CornerRadius(4f))
        drawRoundRect(CheerfulRed, Offset(cx - r * 0.36f, cy - r * 0.10f), Size(r * 0.72f, r * 0.24f), CornerRadius(4f))
    }

    private fun DrawScope.drawTrainStationArt() {
        val (cx, cy, r) = c()
        drawRoundRect(WoodPlaqueTop, Offset(cx - r * 0.74f, cy - r * 0.36f), Size(r * 1.48f, r * 0.96f), CornerRadius(8f))
        drawCircle(CardWhite, r * 0.24f, Offset(cx, cy - r * 0.48f))
        drawCircle(DeepBlue, r * 0.24f, Offset(cx, cy - r * 0.48f), style = Stroke(3.5f))
    }

    private fun DrawScope.drawHarborAnchorArt(isPier: Boolean) {
        val (cx, cy, r) = c()
        drawRect(SkyBlue, Offset(cx - r, cy + r * 0.24f), Size(r * 2f, r * 0.52f))
        if (isPier) {
            drawRoundRect(WoodPlaqueBottom, Offset(cx - r * 0.82f, cy - r * 0.08f), Size(r * 1.64f, r * 0.28f), CornerRadius(6f))
        } else {
            drawLine(DeepBlue, Offset(cx, cy - r * 0.66f), Offset(cx, cy + r * 0.34f), strokeWidth = 8f, cap = StrokeCap.Round)
            drawArc(DeepBlue, 20f, 140f, false, Offset(cx - r * 0.48f, cy - r * 0.18f), Size(r * 0.96f, r * 0.76f), style = Stroke(8f, cap = StrokeCap.Round))
        }
    }

    private fun DrawScope.drawMosqueDomeArt() {
        val (cx, cy, r) = c()
        drawArc(FreshGreen, 180f, 180f, true, Offset(cx - r * 0.58f, cy - r * 0.64f), Size(r * 1.16f, r * 0.92f))
        drawRoundRect(CardWhite, Offset(cx - r * 0.62f, cy - r * 0.16f), Size(r * 1.24f, r * 0.78f), CornerRadius(8f))
        drawRoundRect(GoldBevelMid, Offset(cx - r * 0.18f, cy + r * 0.12f), Size(r * 0.36f, r * 0.50f), CornerRadius(14f))
    }

    private fun DrawScope.drawBakeryShopArt() {
        val (cx, cy, r) = c()
        drawRoundRect(Color(0xFFFEF3C7), Offset(cx - r * 0.68f, cy - r * 0.24f), Size(r * 1.36f, r * 0.88f), CornerRadius(10f))
        drawRoundRect(WarmOrange, Offset(cx - r * 0.76f, cy - r * 0.48f), Size(r * 1.52f, r * 0.32f), CornerRadius(8f))
        drawOval(Color(0xFFD97706), Offset(cx - r * 0.34f, cy + r * 0.02f), Size(r * 0.68f, r * 0.36f))
    }

    private fun DrawScope.drawAirportRunwayArt() {
        val (cx, cy, r) = c()
        drawRoundRect(Color(0xFF475569), Offset(cx - r * 0.84f, cy + r * 0.18f), Size(r * 1.68f, r * 0.44f), CornerRadius(8f))
        drawRoundRect(SkyBlue, Offset(cx - r * 0.48f, cy - r * 0.46f), Size(r * 0.96f, r * 0.30f), CornerRadius(12f))
    }

    private fun DrawScope.drawZooGateArt() {
        val (cx, cy, r) = c()
        drawArc(WoodPlaqueTop, 180f, 180f, false, Offset(cx - r * 0.74f, cy - r * 0.74f), Size(r * 1.48f, r * 1.38f), style = Stroke(14f, cap = StrokeCap.Round))
        drawCircle(FreshGreen, r * 0.24f, Offset(cx, cy + r * 0.20f))
    }

    private fun DrawScope.drawClassroomDesksArt() {
        val (cx, cy, r) = c()
        drawRoundRect(DarkGreen, Offset(cx - r * 0.66f, cy - r * 0.64f), Size(r * 1.32f, r * 0.68f), CornerRadius(8f))
        drawRoundRect(WoodPlaqueTop, Offset(cx - r * 0.48f, cy + r * 0.22f), Size(r * 0.96f, r * 0.38f), CornerRadius(6f))
    }

    private fun DrawScope.drawPaperSheetsArt() {
        val (cx, cy, r) = c()
        drawRoundRect(SkyBlueLight, Offset(cx - r * 0.48f, cy - r * 0.62f), Size(r * 0.88f, r * 1.12f), CornerRadius(8f))
        drawRoundRect(CardWhite, Offset(cx - r * 0.32f, cy - r * 0.48f), Size(r * 0.88f, r * 1.12f), CornerRadius(8f))
    }

    private fun DrawScope.drawMagnetArt() {
        val (cx, cy, r) = c()
        drawArc(CheerfulRed, 180f, 180f, false, Offset(cx - r * 0.56f, cy - r * 0.58f), Size(r * 1.12f, r * 1.24f), style = Stroke(r * 0.26f, cap = StrokeCap.Butt))
        drawRoundRect(Color(0xFFCBD5E1), Offset(cx - r * 0.69f, cy + r * 0.04f), Size(r * 0.26f, r * 0.36f), CornerRadius(4f))
        drawRoundRect(Color(0xFFCBD5E1), Offset(cx + r * 0.43f, cy + r * 0.04f), Size(r * 0.26f, r * 0.36f), CornerRadius(4f))
    }

    private fun DrawScope.drawPaintBrushArt() {
        val (cx, cy, r) = c()
        drawLine(WoodPlaqueTop, Offset(cx - r * 0.58f, cy + r * 0.58f), Offset(cx + r * 0.28f, cy - r * 0.28f), strokeWidth = 14f, cap = StrokeCap.Round)
        drawCircle(VibrantPink, r * 0.26f, Offset(cx + r * 0.46f, cy - r * 0.46f))
    }

    private fun DrawScope.drawCrayonsBoxArt() {
        val (cx, cy, r) = c()
        listOf(CheerfulRed, GoldenYellow, FreshGreen, SkyBlue).forEachIndexed { idx, col ->
            drawRoundRect(col, Offset(cx - r * 0.66f + idx * r * 0.34f, cy - r * 0.62f), Size(r * 0.28f, r * 1.02f), CornerRadius(6f))
        }
        drawRoundRect(WarmOrange, Offset(cx - r * 0.72f, cy + r * 0.04f), Size(r * 1.44f, r * 0.58f), CornerRadius(8f))
    }

    private fun DrawScope.drawFoldedMapArt() {
        val (cx, cy, r) = c()
        drawRoundRect(Color(0xFFFEF3C7), Offset(cx - r * 0.74f, cy - r * 0.52f), Size(r * 1.48f, r * 1.04f), CornerRadius(10f))
        drawCircle(CheerfulRed, r * 0.16f, Offset(cx + r * 0.24f, cy - r * 0.12f))
        drawLine(DeepBlue, Offset(cx - r * 0.44f, cy + r * 0.24f), Offset(cx + r * 0.24f, cy - r * 0.12f), strokeWidth = 5f)
    }

    private fun DrawScope.drawAlphabetBlocksArt() {
        val (cx, cy, r) = c()
        drawRoundRect(DeepPurple, Offset(cx - r * 0.68f, cy), Size(r * 0.62f, r * 0.62f), CornerRadius(8f))
        drawRoundRect(WarmOrange, Offset(cx + r * 0.04f, cy), Size(r * 0.62f, r * 0.62f), CornerRadius(8f))
        drawRoundRect(SkyBlue, Offset(cx - r * 0.32f, cy - r * 0.62f), Size(r * 0.62f, r * 0.62f), CornerRadius(8f))
    }

    private fun DrawScope.drawTeacherBoardArt() {
        val (cx, cy, r) = c()
        drawRoundRect(DarkGreen, Offset(cx - r * 0.72f, cy - r * 0.58f), Size(r * 1.44f, r * 0.92f), CornerRadius(8f))
        drawCircle(Color(0xFFFDBA74), r * 0.24f, Offset(cx - r * 0.44f, cy + r * 0.34f))
    }

    private fun DrawScope.drawBunchBalloonsArt() {
        val (cx, cy, r) = c()
        drawLine(TextDark, Offset(cx, cy + r * 0.24f), Offset(cx, cy + r * 0.86f), strokeWidth = 3f)
        drawCircle(CheerfulRed, r * 0.38f, Offset(cx - r * 0.28f, cy - r * 0.26f))
        drawCircle(SkyBlue, r * 0.38f, Offset(cx + r * 0.28f, cy - r * 0.22f))
        drawCircle(GoldenYellow, r * 0.38f, Offset(cx, cy - r * 0.46f))
    }

    private fun DrawScope.drawGiftBoxArt() {
        val (cx, cy, r) = c()
        drawRoundRect(VibrantPink, Offset(cx - r * 0.64f, cy - r * 0.32f), Size(r * 1.28f, r * 0.96f), CornerRadius(12f))
        drawRoundRect(GoldenYellow, Offset(cx - r * 0.14f, cy - r * 0.32f), Size(r * 0.28f, r * 0.96f), CornerRadius(4f))
        drawRoundRect(GoldenYellow, Offset(cx - r * 0.64f, cy + r * 0.04f), Size(r * 1.28f, r * 0.24f), CornerRadius(4f))
        drawCircle(GoldenYellow, r * 0.20f, Offset(cx - r * 0.16f, cy - r * 0.46f))
        drawCircle(GoldenYellow, r * 0.20f, Offset(cx + r * 0.16f, cy - r * 0.46f))
    }

    private fun DrawScope.drawPuzzlePieceArt() {
        val (cx, cy, r) = c()
        drawRoundRect(SkyBlue, Offset(cx - r * 0.56f, cy - r * 0.44f), Size(r * 1.12f, r * 1.12f), CornerRadius(14f))
        drawCircle(SkyBlue, r * 0.24f, Offset(cx, cy - r * 0.48f))
        drawCircle(SkyBlue, r * 0.24f, Offset(cx + r * 0.58f, cy + r * 0.12f))
    }

    private fun DrawScope.drawSwingSetArt() {
        val (cx, cy, r) = c()
        drawLine(DeepBlue, Offset(cx - r * 0.68f, cy - r * 0.68f), Offset(cx + r * 0.68f, cy - r * 0.68f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawLine(WoodPlaqueBottom, Offset(cx - r * 0.30f, cy - r * 0.68f), Offset(cx - r * 0.30f, cy + r * 0.44f), strokeWidth = 4f)
        drawLine(WoodPlaqueBottom, Offset(cx + r * 0.30f, cy - r * 0.68f), Offset(cx + r * 0.30f, cy + r * 0.44f), strokeWidth = 4f)
        drawRoundRect(WarmOrange, Offset(cx - r * 0.42f, cy + r * 0.42f), Size(r * 0.84f, r * 0.18f), CornerRadius(6f))
    }

    private fun DrawScope.drawWhistleArt() {
        val (cx, cy, r) = c()
        drawCircle(SkyBlue, r * 0.46f, Offset(cx - r * 0.18f, cy + r * 0.12f))
        drawRoundRect(DeepBlue, Offset(cx - r * 0.10f, cy - r * 0.34f), Size(r * 0.90f, r * 0.36f), CornerRadius(8f))
    }

    private fun DrawScope.drawCarnivalMaskArt() {
        val (cx, cy, r) = c()
        drawOval(DeepPurple, Offset(cx - r * 0.78f, cy - r * 0.32f), Size(r * 1.56f, r * 0.74f))
        drawCircle(CardWhite, r * 0.20f, Offset(cx - r * 0.34f, cy + r * 0.04f))
        drawCircle(CardWhite, r * 0.20f, Offset(cx + r * 0.34f, cy + r * 0.04f))
    }

    private fun DrawScope.drawRibbonMedalArt() {
        val (cx, cy, r) = c()
        drawCircle(GoldBevelMid, r * 0.54f, Offset(cx, cy - r * 0.14f))
        drawCircle(GoldBevelLight, r * 0.34f, Offset(cx, cy - r * 0.14f))
        drawRoundRect(CheerfulRed, Offset(cx - r * 0.28f, cy + r * 0.34f), Size(r * 0.22f, r * 0.48f), CornerRadius(4f))
        drawRoundRect(CheerfulRed, Offset(cx + r * 0.06f, cy + r * 0.34f), Size(r * 0.22f, r * 0.48f), CornerRadius(4f))
    }

    private fun DrawScope.drawOpenStorybookArt() {
        val (cx, cy, r) = c()
        drawRoundRect(DeepPurple, Offset(cx - r * 0.80f, cy - r * 0.48f), Size(r * 1.60f, r * 1.00f), CornerRadius(10f))
        drawRoundRect(CardWhite, Offset(cx - r * 0.70f, cy - r * 0.40f), Size(r * 0.66f, r * 0.84f), CornerRadius(6f))
        drawRoundRect(CardWhite, Offset(cx + r * 0.04f, cy - r * 0.40f), Size(r * 0.66f, r * 0.84f), CornerRadius(6f))
    }

    private fun DrawScope.drawWoodenCartArt() {
        val (cx, cy, r) = c()
        drawRoundRect(WoodPlaqueTop, Offset(cx - r * 0.66f, cy - r * 0.34f), Size(r * 1.32f, r * 0.62f), CornerRadius(10f))
        drawCircle(WoodPlaqueShadow, r * 0.24f, Offset(cx - r * 0.42f, cy + r * 0.42f))
        drawCircle(WoodPlaqueShadow, r * 0.24f, Offset(cx + r * 0.42f, cy + r * 0.42f))
    }

    private fun DrawScope.drawScooterBikeArt() {
        val (cx, cy, r) = c()
        drawCircle(TextDark, r * 0.26f, Offset(cx - r * 0.48f, cy + r * 0.38f))
        drawCircle(TextDark, r * 0.26f, Offset(cx + r * 0.48f, cy + r * 0.38f))
        drawRoundRect(CheerfulRed, Offset(cx - r * 0.44f, cy - r * 0.14f), Size(r * 0.92f, r * 0.40f), CornerRadius(12f))
        drawLine(DeepBlue, Offset(cx + r * 0.34f, cy - r * 0.56f), Offset(cx + r * 0.48f, cy + r * 0.36f), strokeWidth = 8f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawTireWheelArt() {
        val (cx, cy, r) = c()
        drawCircle(Color(0xFF334155), r * 0.80f, Offset(cx, cy))
        drawCircle(Color(0xFFCBD5E1), r * 0.42f, Offset(cx, cy))
        drawCircle(Color(0xFF64748B), r * 0.16f, Offset(cx, cy))
    }

    private fun DrawScope.drawSpringBlossomArt() {
        val (cx, cy, r) = c()
        listOf(Offset(-0.34f, 0f), Offset(0.34f, 0f), Offset(0f, -0.34f), Offset(0f, 0.34f)).forEach { (dx, dy) ->
            drawCircle(VibrantPink, r * 0.28f, Offset(cx + r * dx, cy + r * dy))
        }
        drawCircle(GoldenYellow, r * 0.22f, Offset(cx, cy))
    }

    private fun DrawScope.drawSummerSunBeachArt() {
        val (cx, cy, r) = c()
        drawCircle(GoldenYellow, r * 0.44f, Offset(cx - r * 0.22f, cy - r * 0.28f))
        drawOval(SkyBlue, Offset(cx - r * 0.82f, cy + r * 0.16f), Size(r * 1.64f, r * 0.50f))
    }

    private fun DrawScope.drawAutumnLeafArt() {
        val (cx, cy, r) = c()
        drawOval(WarmOrange, Offset(cx - r * 0.46f, cy - r * 0.64f), Size(r * 0.92f, r * 1.18f))
        drawLine(WoodPlaqueShadow, Offset(cx, cy - r * 0.54f), Offset(cx, cy + r * 0.72f), strokeWidth = 5f)
    }

    private fun DrawScope.drawWinterSnowmanArt() {
        val (cx, cy, r) = c()
        drawCircle(CardWhite, r * 0.46f, Offset(cx, cy + r * 0.34f))
        drawCircle(CardWhite, r * 0.32f, Offset(cx, cy - r * 0.24f))
        drawCircle(SkyBlueLight, r * 0.46f, Offset(cx, cy + r * 0.34f), style = Stroke(3f))
        drawCircle(WarmOrange, r * 0.08f, Offset(cx + r * 0.10f, cy - r * 0.22f))
    }

    private fun DrawScope.drawThunderCloudArt() {
        val (cx, cy, r) = c()
        drawCircle(Color(0xFF64748B), r * 0.38f, Offset(cx - r * 0.28f, cy - r * 0.28f))
        drawCircle(Color(0xFF94A3B8), r * 0.44f, Offset(cx + r * 0.18f, cy - r * 0.26f))
        val bolt = Path().apply {
            moveTo(cx + r * 0.06f, cy + r * 0.02f)
            lineTo(cx - r * 0.18f, cy + r * 0.40f)
            lineTo(cx + r * 0.04f, cy + r * 0.40f)
            lineTo(cx - r * 0.10f, cy + r * 0.82f)
        }
        drawPath(bolt, GoldenYellow, style = Stroke(8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    private fun DrawScope.drawTreeShadowArt() {
        val (cx, cy, r) = c()
        drawOval(Color(0xFF475569).copy(alpha = 0.40f), Offset(cx - r * 0.10f, cy + r * 0.28f), Size(r * 0.90f, r * 0.34f))
        drawCircle(FreshGreen, r * 0.36f, Offset(cx - r * 0.30f, cy - r * 0.20f))
        drawRoundRect(WoodPlaqueBottom, Offset(cx - r * 0.38f, cy + r * 0.08f), Size(r * 0.16f, r * 0.44f), CornerRadius(4f))
    }

    private fun DrawScope.drawGentleBreezeArt() {
        val (cx, cy, r) = c()
        listOf(-0.34f, 0f, 0.34f).forEach { dy ->
            drawLine(SkyBlue, Offset(cx - r * 0.74f, cy + r * dy), Offset(cx + r * 0.56f, cy + r * dy), strokeWidth = 7f, cap = StrokeCap.Round)
            drawArc(SkyBlue, -90f, 220f, false, Offset(cx + r * 0.36f, cy + r * (dy - 0.18f)), Size(r * 0.36f, r * 0.36f), style = Stroke(7f))
        }
    }

    private fun DrawScope.drawSunriseArt() {
        val (cx, cy, r) = c()
        drawArc(GoldenYellow, 180f, 180f, true, Offset(cx - r * 0.52f, cy - r * 0.22f), Size(r * 1.04f, r * 0.96f))
        drawRoundRect(MeadowHighlight, Offset(cx - r * 0.86f, cy + r * 0.24f), Size(r * 1.72f, r * 0.38f), CornerRadius(8f))
    }

    private fun DrawScope.drawSunsetArt() {
        val (cx, cy, r) = c()
        drawArc(WarmOrange, 180f, 180f, true, Offset(cx - r * 0.52f, cy - r * 0.22f), Size(r * 1.04f, r * 0.96f))
        drawRoundRect(DeepPurple, Offset(cx - r * 0.86f, cy + r * 0.24f), Size(r * 1.72f, r * 0.38f), CornerRadius(8f))
    }

    private fun DrawScope.drawStarryNightArt() {
        val (cx, cy, r) = c()
        drawCircle(Color(0xFF1E1B4B), r * 0.82f, Offset(cx, cy))
        drawCircle(GoldenYellow, r * 0.36f, Offset(cx - r * 0.16f, cy - r * 0.12f))
        drawCircle(Color(0xFF1E1B4B), r * 0.32f, Offset(cx + r * 0.04f, cy - r * 0.18f))
        drawCircle(CardWhite, r * 0.08f, Offset(cx + r * 0.34f, cy - r * 0.28f))
    }

    private fun DrawScope.drawBrightDaySunArt() {
        val (cx, cy, r) = c()
        drawCircle(SkyBlueLight, r * 0.80f, Offset(cx, cy))
        drawCircle(GoldenYellow, r * 0.46f, Offset(cx, cy))
    }

    private fun DrawScope.drawPersonBust(
        shirt: Color,
        hasMustache: Boolean = false,
        hasGlasses: Boolean = false,
        hasHijab: Boolean = false,
        hasCap: Boolean = false,
        hasBow: Boolean = false,
        isSmall: Boolean = false
    ) {
        val (cx, cy, r) = c()
        val scale = if (isSmall) 0.82f else 1f
        drawRoundRect(shirt, Offset(cx - r * 0.56f * scale, cy + r * 0.16f), Size(r * 1.12f * scale, r * 0.62f * scale), CornerRadius(24f))
        if (hasHijab) {
            drawCircle(shirt, r * 0.48f * scale, Offset(cx, cy - r * 0.24f))
        }
        drawCircle(Color(0xFFFED7AA), r * 0.38f * scale, Offset(cx, cy - r * 0.22f))
        if (hasCap) {
            drawArc(DeepBlue, 180f, 180f, true, Offset(cx - r * 0.40f, cy - r * 0.66f), Size(r * 0.80f, r * 0.52f))
        }
        if (hasBow) {
            drawCircle(CheerfulRed, r * 0.14f, Offset(cx + r * 0.28f, cy - r * 0.54f))
        }
        if (hasMustache) {
            drawRoundRect(WoodPlaqueShadow, Offset(cx - r * 0.18f, cy - r * 0.08f), Size(r * 0.36f, r * 0.10f), CornerRadius(4f))
        }
        if (hasGlasses) {
            drawCircle(TextDark, r * 0.12f, Offset(cx - r * 0.16f, cy - r * 0.26f), style = Stroke(3f))
        }
    }

    private fun DrawScope.drawBabyPacifierArt() {
        val (cx, cy, r) = c()
        drawCircle(SkyBlue, r * 0.42f, Offset(cx, cy - r * 0.08f))
        drawCircle(CardWhite, r * 0.30f, Offset(cx, cy + r * 0.36f), style = Stroke(8f))
    }

    private fun DrawScope.drawPoliceBadgeHatArt() {
        val (cx, cy, r) = c()
        drawRoundRect(DeepBlue, Offset(cx - r * 0.66f, cy - r * 0.48f), Size(r * 1.32f, r * 0.72f), CornerRadius(24f))
        drawCircle(GoldBevelMid, r * 0.22f, Offset(cx, cy - r * 0.12f))
    }

    private fun DrawScope.drawStethoscopeArt() {
        val (cx, cy, r) = c()
        drawArc(DeepBlue, 0f, 180f, false, Offset(cx - r * 0.52f, cy - r * 0.48f), Size(r * 1.04f, r * 1.04f), style = Stroke(10f, cap = StrokeCap.Round))
        drawCircle(Color(0xFF94A3B8), r * 0.24f, Offset(cx, cy + r * 0.56f))
    }

    private fun DrawScope.drawHardHatArt() {
        val (cx, cy, r) = c()
        drawArc(GoldenYellow, 180f, 180f, true, Offset(cx - r * 0.68f, cy - r * 0.48f), Size(r * 1.36f, r * 1.06f))
        drawRoundRect(WarmOrange, Offset(cx - r * 0.80f, cy), Size(r * 1.60f, r * 0.20f), CornerRadius(8f))
    }

    private fun DrawScope.drawArtistPaletteArt() {
        val (cx, cy, r) = c()
        drawOval(Color(0xFFFEF3C7), Offset(cx - r * 0.76f, cy - r * 0.54f), Size(r * 1.52f, r * 1.08f))
        drawCircle(CheerfulRed, r * 0.14f, Offset(cx - r * 0.36f, cy - r * 0.14f))
        drawCircle(DeepBlue, r * 0.14f, Offset(cx, cy - r * 0.26f))
        drawCircle(FreshGreen, r * 0.14f, Offset(cx + r * 0.34f, cy - r * 0.10f))
    }

    private fun DrawScope.drawPilotWingsArt() {
        val (cx, cy, r) = c()
        val wing = Path().apply {
            moveTo(cx - r * 0.86f, cy - r * 0.18f)
            lineTo(cx + r * 0.86f, cy - r * 0.18f)
            lineTo(cx + r * 0.64f, cy + r * 0.24f)
            lineTo(cx - r * 0.64f, cy + r * 0.24f)
            close()
        }
        drawPath(wing, GoldBevelMid)
        drawCircle(DeepBlue, r * 0.26f, Offset(cx, cy))
    }

    private fun DrawScope.drawStrawHatWheatArt() {
        val (cx, cy, r) = c()
        drawArc(GoldenYellow, 180f, 180f, true, Offset(cx - r * 0.46f, cy - r * 0.46f), Size(r * 0.92f, r * 0.82f))
        drawOval(Color(0xFFFDE047), Offset(cx - r * 0.84f, cy - r * 0.10f), Size(r * 1.68f, r * 0.36f))
        drawRoundRect(CheerfulRed, Offset(cx - r * 0.46f, cy - r * 0.14f), Size(r * 0.92f, r * 0.14f), CornerRadius(4f))
    }
}
