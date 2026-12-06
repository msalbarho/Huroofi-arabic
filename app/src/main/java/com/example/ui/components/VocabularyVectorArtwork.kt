package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.ButtonGoldShadow
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.WarmOrange
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Distinct vector-canvas illustrations for expanded Phase 08A vocabulary words,
 * missing AudioCatalog letter word1/word2 illustrations, colors, numbers (1..10),
 * geometric shapes, nature, weather, home, school, clothes, food, animals, and transport.
 *
 * Strictly zero emojis and zero fallback reuse across unrelated concepts.
 */
object VocabularyVectorArtwork {

    private val coreVocabularyVectorKeys: Set<String> = setOf(
        // Numbers 1..10 (1..4 in HuroofiCartoonArtwork too)
        "خَمْسَةٌ", "سِتَّةٌ", "سَبْعَةٌ", "ثَمَانِيَةٌ", "تِسْعَةٌ", "عَشَرَةٌ",
        // Colors
        "بُرْتُقَالِيٌّ", "بَنَفْسَجِيٌّ", "وَرْدِيٌّ", "بُنِّيٌّ", "أَبْيَضُ", "أَسْوَدُ", "رَمَادِيٌّ",
        // Shapes
        "دَائِرَةٌ", "مُرَبَّعٌ", "مُثَلَّثٌ", "مُسْتَطِيلٌ", "نَجْمَةٌ", "قَلْبٌ", "هِلَالٌ", "بَيْضَاوِيٌّ", "مُعَيَّنٌ", "مُكَعَّبٌ",
        // Animals & Birds & Insects (filling all AudioCatalog + expanded animal visuals)
        "أَرْنَبٌ", "دِيكٌ", "نِمْرٌ", "ذِئْبٌ", "حَمَامَةٌ", "سُلَحْفَاةٌ", "حُوتٌ", "بُومَةٌ",
        "كَلْبٌ", "بَقَرَةٌ", "مَاعِزٌ", "بَبَّغَاءُ", "طَاوُوسٌ", "بَجَعَةٌ", "بَطْرِيقٌ", "نَمْلَةٌ",
        "يَمَامَةٌ", "عَنْكَبُوتٌ", "قُنْفُذٌ", "دُلْفِينٌ", "كَنُوسٌ", "غُرَابٌ", "كَتْكُوتٌ", "فَأْرٌ",
        // Fruits & Vegetables & Food
        "بِطِّيخٌ", "أَنَانَاسٌ", "مَانْجُو", "كَرَزٌ", "تِينٌ", "تَمْرٌ", "كُمَّثْرَى", "خَوْخٌ",
        "بَصَلٌ", "بَطَاطِسُ", "فُلْفُلٌ", "بَاذِنْجَانٌ", "ذُرَةٌ", "ثُومٌ",
        "عَسَلٌ", "بَيْضٌ", "كَعْكَةٌ", "مَاءٌ", "عَصِيرٌ", "شَايٌ", "حَسَاءٌ", "مِلْحٌ",
        // Nature & Weather & Seasons
        "قَمَرٌ", "غَيْمَةٌ", "مَطَرٌ", "ثَلْجٌ", "بَحْرٌ", "نَهْرٌ", "جَبَلٌ", "صَحْرَاءُ",
        "وَرَقَةٌ", "زَهْرَةٌ", "نَخْلَةٌ", "بَرْقٌ", "رِيحٌ", "قَوْسُ قُزَحَ", "شَاطِئٌ", "جَزِيرَةٌ",
        // Transport
        "دَرَّاجَةٌ", "حَافِلَةٌ", "صَارُوخٌ", "قَارِبٌ", "شَاحِنَةٌ", "مِرْوَحِيَّةٌ", "غَوَّاصَةٌ", "سَيَّارَةُ إِسْعَافٍ",
        // Home & Objects & Clothes & Toys & School & Body
        "بَابٌ", "نَافِذَةٌ", "مِفْتَاحٌ", "سَرِيرٌ", "كُرْسِيٌّ", "طَاوِلَةٌ", "مِصْبَاحٌ", "سَاعَةٌ",
        "كُرَةٌ", "لُعْبَةٌ", "دُمْيَةٌ", "طَائِرَةٌ وَرَقِيَّةٌ", "تَاجٌ", "خَيْمَةٌ", "ظَرْفٌ",
        "سَبُّورَةٌ", "مِسْطَرَةٌ", "مِقَصٌّ", "مِمْحَاةٌ", "جَرَسٌ", "حَاسُوبٌ",
        "فُسْتَانٌ", "بِنْطَالٌ", "جَوْرَبٌ", "مِعْطَفٌ", "نَظَّارَةٌ",
        "عَيْنٌ", "أُذُنٌ", "أَنْفٌ", "فَمٌ", "قَدَمٌ", "شَعْرٌ",
        "طَبْلٌ", "ضَوْءٌ", "وِسَادَةٌ", "مِرْآةٌ", "صُنْدُوقٌ", "قَصْرٌ", "جِسْرٌ",
        "ذَيْلٌ", "رِيشَةٌ"
    )

    val supportedVocabularyVectorKeys: Set<String> =
        coreVocabularyVectorKeys + VocabularyVectorArtworkExtended.extendedKeys

    fun drawVocabularyVectorArt(scope: DrawScope, key: String): Boolean {
        if (VocabularyVectorArtworkExtended.drawExtendedVectorArt(scope, key)) return true
        if (key !in coreVocabularyVectorKeys) return false
        with(scope) {
            when (key) {
                // Numbers 5..10
                "خَمْسَةٌ" -> drawDigitBadge("٥", Color(0xFFEC4899))
                "سِتَّةٌ" -> drawDigitBadge("٦", Color(0xFF0EA5E9))
                "سَبْعَةٌ" -> drawDigitBadge("٧", Color(0xFF10B981))
                "ثَمَانِيَةٌ" -> drawDigitBadge("٨", Color(0xFFF59E0B))
                "تِسْعَةٌ" -> drawDigitBadge("٩", Color(0xFF8B5CF6))
                "عَشَرَةٌ" -> drawDigitBadge("١٠", CheerfulRed)

                // Colors
                "بُرْتُقَالِيٌّ" -> drawPaintPaletteBlob(WarmOrange)
                "بَنَفْسَجِيٌّ" -> drawPaintPaletteBlob(DeepPurple)
                "وَرْدِيٌّ" -> drawPaintPaletteBlob(Color(0xFFF472B6))
                "بُنِّيٌّ" -> drawPaintPaletteBlob(Color(0xFF92400E))
                "أَبْيَضُ" -> drawPaintPaletteBlob(Color(0xFFF8FAFC), outline = Color(0xFF94A3B8))
                "أَسْوَدُ" -> drawPaintPaletteBlob(Color(0xFF1E293B))
                "رَمَادِيٌّ" -> drawPaintPaletteBlob(Color(0xFF94A3B8))

                // Shapes
                "دَائِرَةٌ" -> drawGeometricShape("circle")
                "مُرَبَّعٌ" -> drawGeometricShape("square")
                "مُثَلَّثٌ" -> drawGeometricShape("triangle")
                "مُسْتَطِيلٌ" -> drawGeometricShape("rect")
                "نَجْمَةٌ" -> drawGeometricShape("star")
                "قَلْبٌ" -> drawHeartVector()
                "هِلَالٌ" -> drawCrescentVector()
                "بَيْضَاوِيٌّ" -> drawGeometricShape("oval")
                "مُعَيَّنٌ" -> drawGeometricShape("diamond")
                "مُكَعَّبٌ" -> drawCubeVector()

                // Animals & Birds
                "أَرْنَبٌ" -> drawRabbitArt()
                "دِيكٌ" -> drawRoosterArt()
                "نِمْرٌ" -> drawTigerArt()
                "ذِئْبٌ" -> drawWolfArt()
                "حَمَامَةٌ", "يَمَامَةٌ" -> drawDoveArt(isWhite = key == "يَمَامَةٌ")
                "سُلَحْفَاةٌ" -> drawTurtleArt()
                "حُوتٌ" -> drawWhaleArt()
                "بُومَةٌ" -> drawOwlArt()
                "كَلْبٌ" -> drawPuppyArt()
                "بَقَرَةٌ" -> drawCowArt()
                "مَاعِزٌ" -> drawGoatArt()
                "بَبَّغَاءُ" -> drawParrotArt()
                "طَاوُوسٌ" -> drawPeacockArt()
                "بَجَعَةٌ" -> drawSwanArt()
                "بَطْرِيقٌ" -> drawPenguinArt()
                "نَمْلَةٌ" -> drawAntArt()
                "عَنْكَبُوتٌ" -> drawSpiderArt()
                "قُنْفُذٌ" -> drawHedgehogArt()
                "دُلْفِينٌ" -> drawDolphinArt()
                "كَنُوسٌ" -> drawKangarooArt()
                "غُرَابٌ" -> drawCrowArt()
                "كَتْكُوتٌ" -> drawChickArt()
                "فَأْرٌ" -> drawMouseArt()

                // Fruits, Vegetables & Food
                "بِطِّيخٌ" -> drawWatermelonSliceArt()
                "أَنَانَاسٌ" -> drawPineappleArt()
                "مَانْجُو" -> drawMangoArt()
                "كَرَزٌ" -> drawTwinCherriesArt()
                "تِينٌ" -> drawFigArt()
                "تَمْرٌ" -> drawDatesArt()
                "كُمَّثْرَى" -> drawPearArt()
                "خَوْخٌ" -> drawPeachArt()
                "بَصَلٌ" -> drawOnionArt()
                "بَطَاطِسُ" -> drawPotatoArt()
                "فُلْفُلٌ" -> drawPepperArt()
                "بَاذِنْجَانٌ" -> drawEggplantArt()
                "ذُرَةٌ" -> drawCobCornArt()
                "ثُومٌ" -> drawGarlicArt()
                "عَسَلٌ" -> drawHoneyJarArt()
                "بَيْضٌ" -> drawEggArt()
                "كَعْكَةٌ" -> drawCakeArt()
                "مَاءٌ" -> drawWaterGlassArt()
                "عَصِيرٌ" -> drawJuiceCupArt()
                "شَايٌ" -> drawTeaCupArt()
                "حَسَاءٌ" -> drawSoupBowlArt()
                "مِلْحٌ" -> drawSaltShakerArt()

                // Nature & Weather
                "قَمَرٌ" -> drawFullMoonArt()
                "غَيْمَةٌ" -> drawCloudArt()
                "مَطَرٌ" -> drawRainCloudArt()
                "ثَلْجٌ" -> drawSnowflakeArt()
                "بَحْرٌ" -> drawSeaWavesArt()
                "نَهْرٌ" -> drawRiverArt()
                "جَبَلٌ" -> drawMountainArt()
                "صَحْرَاءُ" -> drawDesertDunesArt()
                "وَرَقَةٌ" -> drawGreenLeafArt()
                "زَهْرَةٌ" -> drawFlowerBlossomArt()
                "نَخْلَةٌ" -> drawPalmTreeArt()
                "بَرْقٌ" -> drawLightningArt()
                "رِيحٌ" -> drawWindSwirlArt()
                "قَوْسُ قُزَحَ" -> drawRainbowArt()
                "شَاطِئٌ" -> drawBeachArt()
                "جَزِيرَةٌ" -> drawIslandArt()

                // Transport
                "دَرَّاجَةٌ" -> drawBicycleArt()
                "حَافِلَةٌ" -> drawBusArt()
                "صَارُوخٌ" -> drawRocketArt()
                "قَارِبٌ" -> drawSailboatArt()
                "شَاحِنَةٌ" -> drawTruckArt()
                "مِرْوَحِيَّةٌ" -> drawHelicopterArt()
                "غَوَّاصَةٌ" -> drawSubmarineArt()
                "سَيَّارَةُ إِسْعَافٍ" -> drawAmbulanceArt()

                // Home, Toys, School, Clothes & Body
                "بَابٌ" -> drawDoorArt()
                "نَافِذَةٌ" -> drawWindowArt()
                "مِفْتَاحٌ" -> drawKeyArt()
                "سَرِيرٌ" -> drawBedArt()
                "كُرْسِيٌّ" -> drawChairArt()
                "طَاوِلَةٌ" -> drawTableArt()
                "مِصْبَاحٌ", "ضَوْءٌ" -> drawLightBulbArt(isSunburst = key == "ضَوْءٌ")
                "سَاعَةٌ" -> drawClockArt()
                "كُرَةٌ" -> drawSoccerBallArt()
                "لُعْبَةٌ", "دُمْيَةٌ" -> drawTeddyToyArt()
                "طَائِرَةٌ وَرَقِيَّةٌ" -> drawKiteArt()
                "تَاجٌ" -> drawRoyalCrownArt()
                "خَيْمَةٌ" -> drawTentArt()
                "ظَرْفٌ" -> drawEnvelopeArt()
                "سَبُّورَةٌ" -> drawChalkboardArt()
                "مِسْطَرَةٌ" -> drawRulerArt()
                "مِقَصٌّ" -> drawScissorsArt()
                "مِمْحَاةٌ" -> drawEraserArt()
                "جَرَسٌ" -> drawBellArt()
                "حَاسُوبٌ" -> drawLaptopArt()
                "فُسْتَانٌ" -> drawDressArt()
                "بِنْطَالٌ" -> drawPantsArt()
                "جَوْرَبٌ" -> drawSockArt()
                "مِعْطَفٌ" -> drawCoatArt()
                "نَظَّارَةٌ" -> drawGlassesArt()
                "عَيْنٌ" -> drawEyeArt()
                "أُذُنٌ" -> drawEarArt()
                "أَنْفٌ" -> drawNoseArt()
                "فَمٌ" -> drawMouthSmileArt()
                "قَدَمٌ" -> drawFootArt()
                "شَعْرٌ" -> drawHairCombArt()
                "طَبْلٌ" -> drawDrumArt()
                "وِسَادَةٌ" -> drawPillowArt()
                "مِرْآةٌ" -> drawMirrorArt()
                "صُنْدُوقٌ" -> drawTreasureBoxArt()
                "قَصْرٌ" -> drawCastleArt()
                "جِسْرٌ" -> drawBridgeArt()
                "ذَيْلٌ" -> drawFluffyTailArt()
                "رِيشَةٌ" -> drawFeatherArt()
            }
        }
        return true
    }

    private fun DrawScope.drawDigitBadge(digit: String, accent: Color) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = size.minDimension * 0.42f
        drawCircle(Brush.radialGradient(listOf(accent.copy(alpha = 0.85f), accent)), radius = r, center = Offset(cx, cy))
        drawCircle(CardWhite, radius = r * 0.78f, center = Offset(cx, cy), style = Stroke(width = r * 0.12f))
        // Dots counting up to visual ornament
        for (i in 0 until 5) {
            val a = -PI.toFloat() / 2f + i * (2f * PI.toFloat() / 5f)
            drawCircle(GoldenYellow, radius = r * 0.08f, center = Offset(cx + cos(a) * r * 0.52f, cy + sin(a) * r * 0.52f))
        }
        drawCircle(CardWhite, radius = r * 0.25f, center = Offset(cx, cy))
        drawCircle(accent, radius = r * 0.13f, center = Offset(cx, cy))
    }

    private fun DrawScope.drawPaintPaletteBlob(color: Color, outline: Color? = null) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.36f
        val blob = Path().apply {
            moveTo(cx, cy - r)
            cubicTo(cx + r * 0.85f, cy - r * 0.95f, cx + r * 1.05f, cy + r * 0.2f, cx + r * 0.55f, cy + r * 0.78f)
            cubicTo(cx + r * 0.15f, cy + r * 1.02f, cx - r * 0.85f, cy + r * 0.9f, cx - r * 0.92f, cy + r * 0.15f)
            cubicTo(cx - r * 0.95f, cy - r * 0.55f, cx - r * 0.5f, cy - r, cx, cy - r)
            close()
        }
        drawPath(blob, color)
        if (outline != null) {
            drawPath(blob, outline, style = Stroke(width = r * 0.10f))
        }
        drawCircle(CardWhite.copy(alpha = 0.55f), radius = r * 0.18f, center = Offset(cx - r * 0.34f, cy - r * 0.32f))
    }

    private fun DrawScope.drawGeometricShape(kind: String) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = size.minDimension * 0.36f
        when (kind) {
            "circle" -> {
                drawCircle(SkyBlue, radius = r, center = Offset(cx, cy))
                drawCircle(DeepBlue, radius = r, center = Offset(cx, cy), style = Stroke(r * 0.12f))
            }
            "square" -> {
                drawRoundRect(FreshGreen, topLeft = Offset(cx - r * 0.85f, cy - r * 0.85f), size = Size(r * 1.7f, r * 1.7f), cornerRadius = CornerRadius(r * 0.16f))
                drawRoundRect(DarkGreen, topLeft = Offset(cx - r * 0.85f, cy - r * 0.85f), size = Size(r * 1.7f, r * 1.7f), cornerRadius = CornerRadius(r * 0.16f), style = Stroke(r * 0.10f))
            }
            "triangle" -> {
                val tri = Path().apply {
                    moveTo(cx, cy - r * 0.9f)
                    lineTo(cx + r * 0.9f, cy + r * 0.75f)
                    lineTo(cx - r * 0.9f, cy + r * 0.75f)
                    close()
                }
                drawPath(tri, WarmOrange)
                drawPath(tri, Color(0xFF9A3412), style = Stroke(r * 0.10f))
            }
            "rect" -> {
                drawRoundRect(DeepPurple, topLeft = Offset(cx - r * 1.05f, cy - r * 0.60f), size = Size(r * 2.10f, r * 1.20f), cornerRadius = CornerRadius(r * 0.14f))
            }
            "oval" -> {
                drawOval(Color(0xFF14B8A6), topLeft = Offset(cx - r * 1.02f, cy - r * 0.64f), size = Size(r * 2.04f, r * 1.28f))
            }
            "diamond" -> {
                val p = Path().apply {
                    moveTo(cx, cy - r * 0.95f)
                    lineTo(cx + r * 0.75f, cy)
                    lineTo(cx, cy + r * 0.95f)
                    lineTo(cx - r * 0.75f, cy)
                    close()
                }
                drawPath(p, Color(0xFFEC4899))
            }
            else -> {
                val star = Path().apply {
                    for (i in 0 until 10) {
                        val rad = if (i % 2 == 0) r * 0.95f else r * 0.44f
                        val ang = -PI.toFloat() / 2f + i * (PI.toFloat() / 5f)
                        val px = cx + cos(ang) * rad
                        val py = cy + sin(ang) * rad
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(star, GoldenYellow)
            }
        }
    }

    private fun DrawScope.drawHeartVector() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.36f
        val p = Path().apply {
            moveTo(cx, cy + r * 0.85f)
            cubicTo(cx - r * 1.25f, cy + r * 0.10f, cx - r * 0.95f, cy - r * 0.95f, cx, cy - r * 0.32f)
            cubicTo(cx + r * 0.95f, cy - r * 0.95f, cx + r * 1.25f, cy + r * 0.10f, cx, cy + r * 0.85f)
            close()
        }
        drawPath(p, Brush.verticalGradient(listOf(Color(0xFFFB7185), CheerfulRed)))
    }

    private fun DrawScope.drawCrescentVector() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = size.minDimension * 0.36f
        drawCircle(GoldenYellow, radius = r * 0.88f, center = Offset(cx, cy))
        drawCircle(Color(0xFF1E293B).copy(alpha = 0.08f), radius = r * 0.75f, center = Offset(cx + r * 0.38f, cy - r * 0.14f))
        drawCircle(CardWhite, radius = r * 0.72f, center = Offset(cx + r * 0.40f, cy - r * 0.16f))
    }

    private fun DrawScope.drawCubeVector() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.34f
        val top = Path().apply {
            moveTo(cx, cy - r * 0.9f); lineTo(cx + r * 0.8f, cy - r * 0.45f)
            lineTo(cx, cy); lineTo(cx - r * 0.8f, cy - r * 0.45f); close()
        }
        val left = Path().apply {
            moveTo(cx - r * 0.8f, cy - r * 0.45f); lineTo(cx, cy)
            lineTo(cx, cy + r * 0.9f); lineTo(cx - r * 0.8f, cy + r * 0.45f); close()
        }
        val right = Path().apply {
            moveTo(cx, cy); lineTo(cx + r * 0.8f, cy - r * 0.45f)
            lineTo(cx + r * 0.8f, cy + r * 0.45f); lineTo(cx, cy + r * 0.9f); close()
        }
        drawPath(top, SkyBlueLight)
        drawPath(left, SkyBlue)
        drawPath(right, DeepBlue)
    }

    private fun DrawScope.drawRabbitArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.60f
        val r = size.minDimension * 0.32f
        drawOval(Color(0xFFF1F5F9), topLeft = Offset(cx - r * 0.52f, cy - r * 1.45f), size = Size(r * 0.36f, r * 0.95f))
        drawOval(Color(0xFFF1F5F9), topLeft = Offset(cx + r * 0.16f, cy - r * 1.45f), size = Size(r * 0.36f, r * 0.95f))
        drawOval(Color(0xFFFDA4AF), topLeft = Offset(cx - r * 0.43f, cy - r * 1.30f), size = Size(r * 0.18f, r * 0.68f))
        drawOval(Color(0xFFFDA4AF), topLeft = Offset(cx + r * 0.25f, cy - r * 1.30f), size = Size(r * 0.18f, r * 0.68f))
        drawCircle(Color(0xFFE2E8F0), radius = r * 0.72f, center = Offset(cx, cy))
        drawCircle(Color(0xFFF8FAFC), radius = r * 0.66f, center = Offset(cx, cy))
        drawCircle(TextDark, radius = r * 0.09f, center = Offset(cx - r * 0.24f, cy - r * 0.10f))
        drawCircle(TextDark, radius = r * 0.09f, center = Offset(cx + r * 0.24f, cy - r * 0.10f))
        drawCircle(Color(0xFFF43F5E), radius = r * 0.10f, center = Offset(cx, cy + r * 0.14f))
    }

    private fun DrawScope.drawRoosterArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.32f
        // Comb
        drawCircle(CheerfulRed, radius = r * 0.20f, center = Offset(cx - r * 0.16f, cy - r * 0.84f))
        drawCircle(CheerfulRed, radius = r * 0.22f, center = Offset(cx + r * 0.05f, cy - r * 0.90f))
        drawCircle(CheerfulRed, radius = r * 0.18f, center = Offset(cx + r * 0.24f, cy - r * 0.80f))
        // Body
        drawOval(WarmOrange, topLeft = Offset(cx - r * 0.72f, cy - r * 0.20f), size = Size(r * 1.25f, r * 0.85f))
        drawCircle(GoldenYellow, radius = r * 0.42f, center = Offset(cx + r * 0.15f, cy - r * 0.45f))
        val beak = Path().apply {
            moveTo(cx + r * 0.52f, cy - r * 0.48f)
            lineTo(cx + r * 0.86f, cy - r * 0.36f)
            lineTo(cx + r * 0.52f, cy - r * 0.24f); close()
        }
        drawPath(beak, Color(0xFFEA580C))
        drawCircle(TextDark, radius = r * 0.07f, center = Offset(cx + r * 0.24f, cy - r * 0.52f))
    }

    private fun DrawScope.drawTigerArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawCircle(WarmOrange, radius = r * 0.22f, center = Offset(cx - r * 0.62f, cy - r * 0.58f))
        drawCircle(WarmOrange, radius = r * 0.22f, center = Offset(cx + r * 0.62f, cy - r * 0.58f))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFDBA74), WarmOrange)), radius = r * 0.78f, center = Offset(cx, cy))
        // Tiger stripes
        drawLine(TextDark, Offset(cx, cy - r * 0.68f), Offset(cx, cy - r * 0.38f), strokeWidth = r * 0.11f, cap = StrokeCap.Round)
        drawLine(TextDark, Offset(cx - r * 0.64f, cy - r * 0.12f), Offset(cx - r * 0.38f, cy - r * 0.04f), strokeWidth = r * 0.09f, cap = StrokeCap.Round)
        drawLine(TextDark, Offset(cx + r * 0.64f, cy - r * 0.12f), Offset(cx + r * 0.38f, cy - r * 0.04f), strokeWidth = r * 0.09f, cap = StrokeCap.Round)
        drawOval(CardWhite, topLeft = Offset(cx - r * 0.34f, cy + r * 0.08f), size = Size(r * 0.68f, r * 0.42f))
        drawCircle(TextDark, radius = r * 0.08f, center = Offset(cx - r * 0.26f, cy - r * 0.16f))
        drawCircle(TextDark, radius = r * 0.08f, center = Offset(cx + r * 0.26f, cy - r * 0.16f))
        drawCircle(Color(0xFF9A3412), radius = r * 0.10f, center = Offset(cx, cy + r * 0.16f))
    }

    private fun DrawScope.drawWolfArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.34f
        val earL = Path().apply { moveTo(cx - r * 0.60f, cy - r * 0.25f); lineTo(cx - r * 0.70f, cy - r * 0.96f); lineTo(cx - r * 0.18f, cy - r * 0.58f); close() }
        val earR = Path().apply { moveTo(cx + r * 0.60f, cy - r * 0.25f); lineTo(cx + r * 0.70f, cy - r * 0.96f); lineTo(cx + r * 0.18f, cy - r * 0.58f); close() }
        drawPath(earL, Color(0xFF64748B)); drawPath(earR, Color(0xFF64748B))
        drawCircle(Color(0xFF94A3B8), radius = r * 0.72f, center = Offset(cx, cy))
        drawOval(Color(0xFFE2E8F0), topLeft = Offset(cx - r * 0.36f, cy + r * 0.04f), size = Size(r * 0.72f, r * 0.50f))
        drawCircle(GoldenYellow, radius = r * 0.09f, center = Offset(cx - r * 0.26f, cy - r * 0.14f))
        drawCircle(GoldenYellow, radius = r * 0.09f, center = Offset(cx + r * 0.26f, cy - r * 0.14f))
        drawCircle(TextDark, radius = r * 0.10f, center = Offset(cx, cy + r * 0.20f))
    }

    private fun DrawScope.drawDoveArt(isWhite: Boolean) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        val base = if (isWhite) Color(0xFFF8FAFC) else Color(0xFFCBD5E1)
        val wing = if (isWhite) SkyBlueLight else Color(0xFF94A3B8)
        drawOval(base, topLeft = Offset(cx - r * 0.72f, cy - r * 0.16f), size = Size(r * 1.24f, r * 0.72f))
        drawCircle(base, radius = r * 0.36f, center = Offset(cx + r * 0.42f, cy - r * 0.32f))
        val wingP = Path().apply {
            moveTo(cx - r * 0.10f, cy - r * 0.08f)
            quadraticTo(cx - r * 0.75f, cy - r * 0.92f, cx - r * 0.86f, cy - r * 0.22f)
            close()
        }
        drawPath(wingP, wing)
        drawOval(WarmOrange, topLeft = Offset(cx + r * 0.68f, cy - r * 0.36f), size = Size(r * 0.30f, r * 0.16f))
        drawCircle(TextDark, radius = r * 0.06f, center = Offset(cx + r * 0.48f, cy - r * 0.38f))
    }

    private fun DrawScope.drawTurtleArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.34f
        drawCircle(FreshGreen, radius = r * 0.28f, center = Offset(cx + r * 0.78f, cy - r * 0.08f))
        drawCircle(TextDark, radius = r * 0.06f, center = Offset(cx + r * 0.85f, cy - r * 0.14f))
        drawOval(DarkGreen, topLeft = Offset(cx - r * 0.76f, cy - r * 0.54f), size = Size(r * 1.44f, r * 0.96f))
        drawOval(FreshGreen, topLeft = Offset(cx - r * 0.46f, cy - r * 0.38f), size = Size(r * 0.84f, r * 0.58f))
        drawCircle(FreshGreen, radius = r * 0.16f, center = Offset(cx - r * 0.46f, cy + r * 0.46f))
        drawCircle(FreshGreen, radius = r * 0.16f, center = Offset(cx + r * 0.34f, cy + r * 0.46f))
    }

    private fun DrawScope.drawWhaleArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.34f
        drawOval(Brush.verticalGradient(listOf(SkyBlue, DeepBlue)), topLeft = Offset(cx - r * 0.88f, cy - r * 0.44f), size = Size(r * 1.65f, r * 0.96f))
        drawOval(SkyBlueLight, topLeft = Offset(cx - r * 0.50f, cy + r * 0.10f), size = Size(r * 0.98f, r * 0.36f))
        drawLine(SkyBlueLight, Offset(cx, cy - r * 0.44f), Offset(cx - r * 0.22f, cy - r * 0.86f), strokeWidth = r * 0.11f, cap = StrokeCap.Round)
        drawLine(SkyBlueLight, Offset(cx, cy - r * 0.44f), Offset(cx + r * 0.22f, cy - r * 0.86f), strokeWidth = r * 0.11f, cap = StrokeCap.Round)
        drawCircle(CardWhite, radius = r * 0.10f, center = Offset(cx - r * 0.44f, cy - r * 0.10f))
        drawCircle(TextDark, radius = r * 0.05f, center = Offset(cx - r * 0.44f, cy - r * 0.10f))
    }

    private fun DrawScope.drawOwlArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawOval(Color(0xFF92400E), topLeft = Offset(cx - r * 0.74f, cy - r * 0.72f), size = Size(r * 1.48f, r * 1.48f))
        drawOval(Color(0xFFFEF3C7), topLeft = Offset(cx - r * 0.44f, cy + r * 0.02f), size = Size(r * 0.88f, r * 0.62f))
        drawCircle(CardWhite, radius = r * 0.28f, center = Offset(cx - r * 0.28f, cy - r * 0.24f))
        drawCircle(CardWhite, radius = r * 0.28f, center = Offset(cx + r * 0.28f, cy - r * 0.24f))
        drawCircle(TextDark, radius = r * 0.12f, center = Offset(cx - r * 0.28f, cy - r * 0.24f))
        drawCircle(TextDark, radius = r * 0.12f, center = Offset(cx + r * 0.28f, cy - r * 0.24f))
        val beak = Path().apply { moveTo(cx - r * 0.12f, cy - r * 0.08f); lineTo(cx + r * 0.12f, cy - r * 0.08f); lineTo(cx, cy + r * 0.14f); close() }
        drawPath(beak, GoldenYellow)
    }

    private fun DrawScope.drawPuppyArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawOval(Color(0xFF92400E), topLeft = Offset(cx - r * 0.94f, cy - r * 0.34f), size = Size(r * 0.40f, r * 0.84f))
        drawOval(Color(0xFF92400E), topLeft = Offset(cx + r * 0.54f, cy - r * 0.34f), size = Size(r * 0.40f, r * 0.84f))
        drawCircle(Color(0xFFD97706), radius = r * 0.70f, center = Offset(cx, cy))
        drawOval(Color(0xFFFEF3C7), topLeft = Offset(cx - r * 0.34f, cy + r * 0.05f), size = Size(r * 0.68f, r * 0.44f))
        drawCircle(TextDark, radius = r * 0.09f, center = Offset(cx - r * 0.24f, cy - r * 0.14f))
        drawCircle(TextDark, radius = r * 0.09f, center = Offset(cx + r * 0.24f, cy - r * 0.14f))
        drawCircle(TextDark, radius = r * 0.11f, center = Offset(cx, cy + r * 0.16f))
    }

    private fun DrawScope.drawCowArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawCircle(CardWhite, radius = r * 0.72f, center = Offset(cx, cy))
        drawCircle(TextDark, radius = r * 0.24f, center = Offset(cx - r * 0.32f, cy - r * 0.26f))
        drawOval(Color(0xFFFDA4AF), topLeft = Offset(cx - r * 0.50f, cy + r * 0.08f), size = Size(r * 1.0f, r * 0.52f))
        drawCircle(TextDark, radius = r * 0.08f, center = Offset(cx + r * 0.26f, cy - r * 0.14f))
        drawCircle(CardWhite, radius = r * 0.08f, center = Offset(cx - r * 0.26f, cy - r * 0.14f))
    }

    private fun DrawScope.drawGoatArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.32f
        drawLine(Color(0xFF78350F), Offset(cx - r * 0.24f, cy - r * 0.58f), Offset(cx - r * 0.48f, cy - r * 1.02f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
        drawLine(Color(0xFF78350F), Offset(cx + r * 0.24f, cy - r * 0.58f), Offset(cx + r * 0.48f, cy - r * 1.02f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFF1F5F9), radius = r * 0.64f, center = Offset(cx, cy))
        drawCircle(TextDark, radius = r * 0.08f, center = Offset(cx - r * 0.22f, cy - r * 0.12f))
        drawCircle(TextDark, radius = r * 0.08f, center = Offset(cx + r * 0.22f, cy - r * 0.12f))
        drawCircle(Color(0xFF94A3B8), radius = r * 0.12f, center = Offset(cx, cy + r * 0.58f))
    }

    private fun DrawScope.drawParrotArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawOval(CheerfulRed, topLeft = Offset(cx - r * 0.50f, cy - r * 0.62f), size = Size(r * 0.96f, r * 1.38f))
        drawOval(FreshGreen, topLeft = Offset(cx - r * 0.48f, cy - r * 0.10f), size = Size(r * 0.62f, r * 0.78f))
        drawOval(GoldenYellow, topLeft = Offset(cx - r * 0.44f, cy - r * 0.04f), size = Size(r * 0.40f, r * 0.40f))
        drawOval(TextDark, topLeft = Offset(cx + r * 0.34f, cy - r * 0.36f), size = Size(r * 0.36f, r * 0.26f))
        drawCircle(CardWhite, radius = r * 0.14f, center = Offset(cx + r * 0.12f, cy - r * 0.34f))
        drawCircle(TextDark, radius = r * 0.07f, center = Offset(cx + r * 0.14f, cy - r * 0.34f))
    }

    private fun DrawScope.drawPeacockArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.36f
        for (i in 0..6) {
            val a = -PI.toFloat() + i * (PI.toFloat() / 6f)
            val fx = cx + cos(a) * r * 0.84f
            val fy = cy + sin(a) * r * 0.84f
            drawCircle(FreshGreen, radius = r * 0.26f, center = Offset(fx, fy))
            drawCircle(DeepBlue, radius = r * 0.12f, center = Offset(fx, fy))
        }
        drawOval(DeepBlue, topLeft = Offset(cx - r * 0.24f, cy - r * 0.24f), size = Size(r * 0.48f, r * 0.78f))
        drawCircle(DeepBlue, radius = r * 0.20f, center = Offset(cx, cy - r * 0.32f))
    }

    private fun DrawScope.drawSwanArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.34f
        drawOval(SkyBlueLight, topLeft = Offset(cx - r * 0.92f, cy + r * 0.30f), size = Size(r * 1.84f, r * 0.44f))
        drawOval(CardWhite, topLeft = Offset(cx - r * 0.74f, cy - r * 0.06f), size = Size(r * 1.24f, r * 0.62f))
        drawLine(CardWhite, Offset(cx + r * 0.28f, cy + r * 0.14f), Offset(cx + r * 0.46f, cy - r * 0.56f), strokeWidth = r * 0.24f, cap = StrokeCap.Round)
        drawOval(WarmOrange, topLeft = Offset(cx + r * 0.50f, cy - r * 0.64f), size = Size(r * 0.32f, r * 0.16f))
    }

    private fun DrawScope.drawPenguinArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawOval(Color(0xFF1E293B), topLeft = Offset(cx - r * 0.62f, cy - r * 0.76f), size = Size(r * 1.24f, r * 1.56f))
        drawOval(CardWhite, topLeft = Offset(cx - r * 0.42f, cy - r * 0.22f), size = Size(r * 0.84f, r * 0.96f))
        drawCircle(TextDark, radius = r * 0.08f, center = Offset(cx - r * 0.20f, cy - r * 0.42f))
        drawCircle(TextDark, radius = r * 0.08f, center = Offset(cx + r * 0.20f, cy - r * 0.42f))
        drawOval(WarmOrange, topLeft = Offset(cx - r * 0.14f, cy - r * 0.30f), size = Size(r * 0.28f, r * 0.18f))
    }

    private fun DrawScope.drawAntArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.34f
        drawCircle(Color(0xFF991B1B), radius = r * 0.28f, center = Offset(cx - r * 0.52f, cy))
        drawCircle(Color(0xFF991B1B), radius = r * 0.22f, center = Offset(cx, cy))
        drawCircle(Color(0xFF991B1B), radius = r * 0.26f, center = Offset(cx + r * 0.46f, cy - r * 0.08f))
        drawCircle(CardWhite, radius = r * 0.07f, center = Offset(cx + r * 0.54f, cy - r * 0.14f))
    }

    private fun DrawScope.drawSpiderArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        for (i in -1..1) {
            drawLine(TextDark, Offset(cx, cy), Offset(cx - r * 0.92f, cy + i * r * 0.38f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
            drawLine(TextDark, Offset(cx, cy), Offset(cx + r * 0.92f, cy + i * r * 0.38f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
        }
        drawCircle(DeepPurple, radius = r * 0.44f, center = Offset(cx, cy))
        drawCircle(CardWhite, radius = r * 0.10f, center = Offset(cx - r * 0.16f, cy - r * 0.08f))
        drawCircle(CardWhite, radius = r * 0.10f, center = Offset(cx + r * 0.16f, cy - r * 0.08f))
    }

    private fun DrawScope.drawHedgehogArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.34f
        drawCircle(Color(0xFF78350F), radius = r * 0.68f, center = Offset(cx - r * 0.12f, cy - r * 0.08f))
        drawOval(Color(0xFFFDE68A), topLeft = Offset(cx, cy - r * 0.30f), size = Size(r * 0.86f, r * 0.68f))
        drawCircle(TextDark, radius = r * 0.09f, center = Offset(cx + r * 0.82f, cy + r * 0.04f))
        drawCircle(TextDark, radius = r * 0.07f, center = Offset(cx + r * 0.48f, cy - r * 0.12f))
    }

    private fun DrawScope.drawDolphinArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawArc(SkyBlue, startAngle = 190f, sweepAngle = 165f, useCenter = false, topLeft = Offset(cx - r * 0.86f, cy - r * 0.64f), size = Size(r * 1.72f, r * 1.24f), style = Stroke(r * 0.46f, cap = StrokeCap.Round))
        drawCircle(TextDark, radius = r * 0.07f, center = Offset(cx + r * 0.54f, cy - r * 0.18f))
    }

    private fun DrawScope.drawKangarooArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.34f
        drawOval(Color(0xFFB45309), topLeft = Offset(cx - r * 0.44f, cy - r * 0.24f), size = Size(r * 0.88f, r * 0.96f))
        drawOval(Color(0xFFFEF3C7), topLeft = Offset(cx - r * 0.26f, cy + r * 0.08f), size = Size(r * 0.52f, r * 0.44f))
        drawCircle(Color(0xFFD97706), radius = r * 0.36f, center = Offset(cx + r * 0.14f, cy - r * 0.48f))
    }

    private fun DrawScope.drawCrowArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.32f
        drawOval(Color(0xFF1E293B), topLeft = Offset(cx - r * 0.66f, cy - r * 0.24f), size = Size(r * 1.16f, r * 0.80f))
        drawCircle(Color(0xFF0F172A), radius = r * 0.36f, center = Offset(cx + r * 0.32f, cy - r * 0.42f))
        drawOval(GoldenYellow, topLeft = Offset(cx + r * 0.56f, cy - r * 0.48f), size = Size(r * 0.36f, r * 0.18f))
        drawCircle(CardWhite, radius = r * 0.08f, center = Offset(cx + r * 0.42f, cy - r * 0.48f))
    }

    private fun DrawScope.drawChickArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.34f
        drawCircle(GoldenYellow, radius = r * 0.66f, center = Offset(cx, cy + r * 0.14f))
        drawCircle(GoldenYellow, radius = r * 0.48f, center = Offset(cx, cy - r * 0.44f))
        drawCircle(TextDark, radius = r * 0.07f, center = Offset(cx - r * 0.18f, cy - r * 0.50f))
        drawCircle(TextDark, radius = r * 0.07f, center = Offset(cx + r * 0.18f, cy - r * 0.50f))
        drawOval(WarmOrange, topLeft = Offset(cx - r * 0.14f, cy - r * 0.42f), size = Size(r * 0.28f, r * 0.16f))
    }

    private fun DrawScope.drawMouseArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.34f
        val furGray = Color(0xFF94A3B8)
        val furLight = Color(0xFFCBD5E1)
        val earPink = Color(0xFFF9A8D4)
        // Curved tail
        val tail = Path().apply {
            moveTo(cx - r * 0.55f, cy + r * 0.36f)
            cubicTo(cx - r * 1.05f, cy + r * 0.32f, cx - r * 1.08f, cy - r * 0.35f, cx - r * 0.78f, cy - r * 0.30f)
        }
        drawPath(tail, earPink, style = Stroke(width = r * 0.10f, cap = StrokeCap.Round))
        // Round ears
        drawCircle(furGray, radius = r * 0.34f, center = Offset(cx - r * 0.38f, cy - r * 0.44f))
        drawCircle(furGray, radius = r * 0.34f, center = Offset(cx + r * 0.38f, cy - r * 0.44f))
        drawCircle(earPink, radius = r * 0.20f, center = Offset(cx - r * 0.38f, cy - r * 0.44f))
        drawCircle(earPink, radius = r * 0.20f, center = Offset(cx + r * 0.38f, cy - r * 0.44f))
        // Head & body
        drawOval(furGray, topLeft = Offset(cx - r * 0.68f, cy - r * 0.40f), size = Size(r * 1.36f, r * 1.10f))
        drawOval(furLight, topLeft = Offset(cx - r * 0.40f, cy + r * 0.02f), size = Size(r * 0.80f, r * 0.56f))
        // Eyes
        drawCircle(TextDark, radius = r * 0.08f, center = Offset(cx - r * 0.22f, cy - r * 0.06f))
        drawCircle(TextDark, radius = r * 0.08f, center = Offset(cx + r * 0.22f, cy - r * 0.06f))
        drawCircle(CardWhite, radius = r * 0.03f, center = Offset(cx - r * 0.24f, cy - r * 0.09f))
        drawCircle(CardWhite, radius = r * 0.03f, center = Offset(cx + r * 0.20f, cy - r * 0.09f))
        // Pink nose & whiskers
        drawCircle(Color(0xFFF43F5E), radius = r * 0.11f, center = Offset(cx, cy + r * 0.20f))
        drawLine(TextDark, Offset(cx - r * 0.22f, cy + r * 0.18f), Offset(cx - r * 0.62f, cy + r * 0.12f), strokeWidth = r * 0.04f, cap = StrokeCap.Round)
        drawLine(TextDark, Offset(cx - r * 0.22f, cy + r * 0.26f), Offset(cx - r * 0.60f, cy + r * 0.34f), strokeWidth = r * 0.04f, cap = StrokeCap.Round)
        drawLine(TextDark, Offset(cx + r * 0.22f, cy + r * 0.18f), Offset(cx + r * 0.62f, cy + r * 0.12f), strokeWidth = r * 0.04f, cap = StrokeCap.Round)
        drawLine(TextDark, Offset(cx + r * 0.22f, cy + r * 0.26f), Offset(cx + r * 0.60f, cy + r * 0.34f), strokeWidth = r * 0.04f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawWatermelonSliceArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.46f
        val r = size.minDimension * 0.40f
        drawArc(FreshGreen, startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = Offset(cx - r, cy - r * 0.3f), size = Size(r * 2f, r * 1.4f))
        drawArc(CheerfulRed, startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = Offset(cx - r * 0.86f, cy - r * 0.22f), size = Size(r * 1.72f, r * 1.16f))
        drawCircle(TextDark, radius = r * 0.05f, center = Offset(cx - r * 0.30f, cy + r * 0.50f))
        drawCircle(TextDark, radius = r * 0.05f, center = Offset(cx + r * 0.25f, cy + r * 0.48f))
    }

    private fun DrawScope.drawPineappleArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.60f
        val r = size.minDimension * 0.32f
        drawLine(FreshGreen, Offset(cx, cy - r * 0.4f), Offset(cx, cy - r * 1.15f), strokeWidth = r * 0.24f, cap = StrokeCap.Round)
        drawLine(FreshGreen, Offset(cx, cy - r * 0.4f), Offset(cx - r * 0.38f, cy - r * 0.98f), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
        drawLine(FreshGreen, Offset(cx, cy - r * 0.4f), Offset(cx + r * 0.38f, cy - r * 0.98f), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
        drawOval(GoldenYellow, topLeft = Offset(cx - r * 0.58f, cy - r * 0.50f), size = Size(r * 1.16f, r * 1.28f))
    }

    private fun DrawScope.drawMangoArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawOval(Brush.verticalGradient(listOf(CheerfulRed, GoldenYellow)), topLeft = Offset(cx - r * 0.64f, cy - r * 0.72f), size = Size(r * 1.28f, r * 1.44f))
        drawOval(FreshGreen, topLeft = Offset(cx + r * 0.06f, cy - r * 0.94f), size = Size(r * 0.48f, r * 0.24f))
    }

    private fun DrawScope.drawTwinCherriesArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.64f
        val r = size.minDimension * 0.32f
        drawLine(FreshGreen, Offset(cx - r * 0.42f, cy), Offset(cx, cy - r * 1.05f), strokeWidth = r * 0.11f, cap = StrokeCap.Round)
        drawLine(FreshGreen, Offset(cx + r * 0.42f, cy), Offset(cx, cy - r * 1.05f), strokeWidth = r * 0.11f, cap = StrokeCap.Round)
        drawCircle(CheerfulRed, radius = r * 0.38f, center = Offset(cx - r * 0.42f, cy + r * 0.10f))
        drawCircle(CheerfulRed, radius = r * 0.38f, center = Offset(cx + r * 0.42f, cy + r * 0.10f))
    }

    private fun DrawScope.drawFigArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.34f
        drawCircle(DeepPurple, radius = r * 0.66f, center = Offset(cx, cy + r * 0.10f))
        drawCircle(Color(0xFFF43F5E), radius = r * 0.36f, center = Offset(cx + r * 0.18f, cy + r * 0.14f))
    }

    private fun DrawScope.drawDatesArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.32f
        drawOval(Color(0xFF78350F), topLeft = Offset(cx - r * 0.78f, cy - r * 0.44f), size = Size(r * 0.88f, r * 0.52f))
        drawOval(Color(0xFF92400E), topLeft = Offset(cx - r * 0.10f, cy - r * 0.16f), size = Size(r * 0.88f, r * 0.52f))
        drawOval(Color(0xFF78350F), topLeft = Offset(cx - r * 0.54f, cy + r * 0.14f), size = Size(r * 0.88f, r * 0.52f))
    }

    private fun DrawScope.drawPearArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.32f
        drawCircle(Color(0xFFA3E635), radius = r * 0.44f, center = Offset(cx, cy - r * 0.34f))
        drawCircle(Color(0xFFA3E635), radius = r * 0.64f, center = Offset(cx, cy + r * 0.22f))
        drawLine(Color(0xFF78350F), Offset(cx, cy - r * 0.76f), Offset(cx + r * 0.12f, cy - r * 1.05f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawPeachArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFED7AA), WarmOrange, Color(0xFFFB7185))), radius = r * 0.76f, center = Offset(cx, cy))
        drawOval(FreshGreen, topLeft = Offset(cx + r * 0.08f, cy - r * 0.96f), size = Size(r * 0.52f, r * 0.26f))
    }

    private fun DrawScope.drawOnionArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.34f
        drawCircle(Color(0xFFE9D5FF), radius = r * 0.68f, center = Offset(cx, cy))
        drawCircle(Color(0xFFC084FC), radius = r * 0.68f, center = Offset(cx, cy), style = Stroke(r * 0.10f))
        drawLine(FreshGreen, Offset(cx, cy - r * 0.68f), Offset(cx, cy - r * 1.04f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawPotatoArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.36f
        drawOval(Color(0xFFD97706), topLeft = Offset(cx - r * 0.86f, cy - r * 0.54f), size = Size(r * 1.72f, r * 1.08f))
        drawCircle(Color(0xFF92400E), radius = r * 0.06f, center = Offset(cx - r * 0.32f, cy - r * 0.10f))
        drawCircle(Color(0xFF92400E), radius = r * 0.06f, center = Offset(cx + r * 0.24f, cy + r * 0.18f))
    }

    private fun DrawScope.drawPepperArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.34f
        drawRoundRect(FreshGreen, topLeft = Offset(cx - r * 0.58f, cy - r * 0.56f), size = Size(r * 1.16f, r * 1.24f), cornerRadius = CornerRadius(r * 0.42f))
        drawLine(DarkGreen, Offset(cx, cy - r * 0.56f), Offset(cx, cy - r * 0.90f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawEggplantArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.34f
        drawOval(DeepPurple, topLeft = Offset(cx - r * 0.48f, cy - r * 0.56f), size = Size(r * 0.96f, r * 1.38f))
        drawOval(FreshGreen, topLeft = Offset(cx - r * 0.34f, cy - r * 0.72f), size = Size(r * 0.68f, r * 0.34f))
    }

    private fun DrawScope.drawCobCornArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawOval(GoldenYellow, topLeft = Offset(cx - r * 0.36f, cy - r * 0.80f), size = Size(r * 0.72f, r * 1.44f))
        drawOval(FreshGreen, topLeft = Offset(cx - r * 0.58f, cy + r * 0.05f), size = Size(r * 0.46f, r * 0.74f))
        drawOval(FreshGreen, topLeft = Offset(cx + r * 0.12f, cy + r * 0.05f), size = Size(r * 0.46f, r * 0.74f))
    }

    private fun DrawScope.drawGarlicArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.34f
        drawCircle(Color(0xFFF8FAFC), radius = r * 0.66f, center = Offset(cx, cy))
        drawCircle(Color(0xFFCBD5E1), radius = r * 0.66f, center = Offset(cx, cy), style = Stroke(r * 0.09f))
        drawOval(Color(0xFFE2E8F0), topLeft = Offset(cx - r * 0.14f, cy - r * 0.92f), size = Size(r * 0.28f, r * 0.38f))
    }

    private fun DrawScope.drawHoneyJarArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.34f
        drawRoundRect(GoldenYellow, topLeft = Offset(cx - r * 0.62f, cy - r * 0.44f), size = Size(r * 1.24f, r * 1.12f), cornerRadius = CornerRadius(r * 0.34f))
        drawRoundRect(Color(0xFF92400E), topLeft = Offset(cx - r * 0.48f, cy - r * 0.72f), size = Size(r * 0.96f, r * 0.30f), cornerRadius = CornerRadius(r * 0.12f))
        drawRoundRect(CardWhite, topLeft = Offset(cx - r * 0.40f, cy - r * 0.06f), size = Size(r * 0.80f, r * 0.42f), cornerRadius = CornerRadius(r * 0.10f))
    }

    private fun DrawScope.drawEggArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawOval(Color(0xFFFEF3C7), topLeft = Offset(cx - r * 0.56f, cy - r * 0.74f), size = Size(r * 1.12f, r * 1.48f))
        drawOval(Color(0xFFF59E0B), topLeft = Offset(cx - r * 0.56f, cy - r * 0.74f), size = Size(r * 1.12f, r * 1.48f), style = Stroke(r * 0.08f))
    }

    private fun DrawScope.drawCakeArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.60f
        val r = size.minDimension * 0.34f
        drawRoundRect(Color(0xFFFDA4AF), topLeft = Offset(cx - r * 0.76f, cy - r * 0.24f), size = Size(r * 1.52f, r * 0.86f), cornerRadius = CornerRadius(r * 0.18f))
        drawRoundRect(CardWhite, topLeft = Offset(cx - r * 0.76f, cy - r * 0.32f), size = Size(r * 1.52f, r * 0.26f), cornerRadius = CornerRadius(r * 0.12f))
        drawLine(SkyBlue, Offset(cx, cy - r * 0.32f), Offset(cx, cy - r * 0.78f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
        drawCircle(GoldenYellow, radius = r * 0.14f, center = Offset(cx, cy - r * 0.90f))
    }

    private fun DrawScope.drawWaterGlassArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawRoundRect(SkyBlueLight, topLeft = Offset(cx - r * 0.50f, cy - r * 0.68f), size = Size(r * 1.0f, r * 1.36f), cornerRadius = CornerRadius(r * 0.16f))
        drawRoundRect(SkyBlue, topLeft = Offset(cx - r * 0.44f, cy - r * 0.22f), size = Size(r * 0.88f, r * 0.84f), cornerRadius = CornerRadius(r * 0.12f))
    }

    private fun DrawScope.drawJuiceCupArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.32f
        drawLine(CheerfulRed, Offset(cx + r * 0.10f, cy - r * 0.44f), Offset(cx + r * 0.40f, cy - r * 0.98f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
        drawRoundRect(WarmOrange, topLeft = Offset(cx - r * 0.48f, cy - r * 0.44f), size = Size(r * 0.96f, r * 1.16f), cornerRadius = CornerRadius(r * 0.18f))
    }

    private fun DrawScope.drawTeaCupArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.32f
        drawCircle(MintLight, radius = r * 0.28f, center = Offset(cx + r * 0.62f, cy), style = Stroke(r * 0.14f))
        drawRoundRect(FreshGreen, topLeft = Offset(cx - r * 0.58f, cy - r * 0.36f), size = Size(r * 1.12f, r * 0.84f), cornerRadius = CornerRadius(r * 0.26f))
        drawLine(Color(0xFFCBD5E1), Offset(cx - r * 0.18f, cy - r * 0.58f), Offset(cx - r * 0.18f, cy - r * 0.88f), strokeWidth = r * 0.10f, cap = StrokeCap.Round)
        drawLine(Color(0xFFCBD5E1), Offset(cx + r * 0.18f, cy - r * 0.58f), Offset(cx + r * 0.18f, cy - r * 0.88f), strokeWidth = r * 0.10f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawSoupBowlArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.36f
        drawArc(WarmOrange, startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = Offset(cx - r * 0.86f, cy - r * 0.34f), size = Size(r * 1.72f, r * 1.24f))
        drawOval(GoldenYellow, topLeft = Offset(cx - r * 0.72f, cy - r * 0.22f), size = Size(r * 1.44f, r * 0.32f))
    }

    private fun DrawScope.drawSaltShakerArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.32f
        drawRoundRect(Color(0xFFE2E8F0), topLeft = Offset(cx - r * 0.44f, cy - r * 0.44f), size = Size(r * 0.88f, r * 1.10f), cornerRadius = CornerRadius(r * 0.18f))
        drawRoundRect(Color(0xFF64748B), topLeft = Offset(cx - r * 0.38f, cy - r * 0.72f), size = Size(r * 0.76f, r * 0.30f), cornerRadius = CornerRadius(r * 0.14f))
    }

    private fun DrawScope.drawFullMoonArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = size.minDimension * 0.36f
        drawCircle(Color(0xFFFEF08A), radius = r, center = Offset(cx, cy))
        drawCircle(Color(0xFFFDE047), radius = r * 0.22f, center = Offset(cx - r * 0.34f, cy - r * 0.22f))
        drawCircle(Color(0xFFFDE047), radius = r * 0.16f, center = Offset(cx + r * 0.28f, cy + r * 0.26f))
    }

    private fun DrawScope.drawCloudArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.32f
        drawCircle(SkyBlueLight, radius = r * 0.52f, center = Offset(cx - r * 0.48f, cy))
        drawCircle(SkyBlueLight, radius = r * 0.64f, center = Offset(cx, cy - r * 0.24f))
        drawCircle(SkyBlueLight, radius = r * 0.48f, center = Offset(cx + r * 0.52f, cy))
        drawRoundRect(SkyBlueLight, topLeft = Offset(cx - r * 0.82f, cy - r * 0.04f), size = Size(r * 1.64f, r * 0.56f), cornerRadius = CornerRadius(r * 0.28f))
    }

    private fun DrawScope.drawRainCloudArt() {
        drawCloudArt()
        val cx = size.width * 0.5f
        val cy = size.height * 0.72f
        val r = size.minDimension * 0.32f
        for (i in -1..1) {
            drawLine(DeepBlue, Offset(cx + i * r * 0.44f, cy), Offset(cx + i * r * 0.44f - r * 0.12f, cy + r * 0.42f), strokeWidth = r * 0.13f, cap = StrokeCap.Round)
        }
    }

    private fun DrawScope.drawSnowflakeArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = size.minDimension * 0.36f
        for (i in 0 until 6) {
            val a = i * (PI.toFloat() / 3f)
            drawLine(SkyBlue, Offset(cx, cy), Offset(cx + cos(a) * r, cy + sin(a) * r), strokeWidth = r * 0.13f, cap = StrokeCap.Round)
        }
        drawCircle(SkyBlueLight, radius = r * 0.24f, center = Offset(cx, cy))
    }

    private fun DrawScope.drawSeaWavesArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.36f
        drawRoundRect(DeepBlue, topLeft = Offset(cx - r, cy - r * 0.18f), size = Size(r * 2f, r * 0.88f), cornerRadius = CornerRadius(r * 0.20f))
        drawArc(SkyBlueLight, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(cx - r * 0.90f, cy - r * 0.44f), size = Size(r * 0.90f, r * 0.52f), style = Stroke(r * 0.14f))
        drawArc(SkyBlueLight, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(cx, cy - r * 0.44f), size = Size(r * 0.90f, r * 0.52f), style = Stroke(r * 0.14f))
    }

    private fun DrawScope.drawRiverArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.38f
        drawRoundRect(Color(0xFF86EFAC), topLeft = Offset(cx - r, cy - r * 0.72f), size = Size(r * 2f, r * 1.44f), cornerRadius = CornerRadius(r * 0.24f))
        val p = Path().apply {
            moveTo(cx - r * 0.34f, cy - r * 0.70f)
            quadraticTo(cx + r * 0.45f, cy, cx - r * 0.28f, cy + r * 0.70f)
        }
        drawPath(p, SkyBlue, style = Stroke(r * 0.42f, cap = StrokeCap.Round))
    }

    private fun DrawScope.drawMountainArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.38f
        val m = Path().apply {
            moveTo(cx - r, cy + r * 0.65f)
            lineTo(cx - r * 0.12f, cy - r * 0.78f)
            lineTo(cx + r, cy + r * 0.65f); close()
        }
        drawPath(m, Color(0xFF64748B))
        val cap = Path().apply {
            moveTo(cx - r * 0.12f, cy - r * 0.78f)
            lineTo(cx - r * 0.42f, cy - r * 0.28f)
            lineTo(cx + r * 0.22f, cy - r * 0.28f); close()
        }
        drawPath(cap, CardWhite)
    }

    private fun DrawScope.drawDesertDunesArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.62f
        val r = size.minDimension * 0.38f
        drawCircle(GoldenYellow, radius = r * 0.28f, center = Offset(cx + r * 0.48f, cy - r * 0.64f))
        drawArc(WarmOrange, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(cx - r, cy - r * 0.24f), size = Size(r * 1.44f, r * 1.06f))
        drawArc(Color(0xFFFBBF24), startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(cx - r * 0.28f, cy - r * 0.12f), size = Size(r * 1.28f, r * 0.94f))
    }

    private fun DrawScope.drawGreenLeafArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.36f
        val leaf = Path().apply {
            moveTo(cx - r * 0.72f, cy + r * 0.54f)
            quadraticTo(cx - r * 0.48f, cy - r * 0.86f, cx + r * 0.78f, cy - r * 0.56f)
            quadraticTo(cx + r * 0.48f, cy + r * 0.78f, cx - r * 0.72f, cy + r * 0.54f)
            close()
        }
        drawPath(leaf, Brush.linearGradient(listOf(Color(0xFF86EFAC), FreshGreen)))
        drawLine(DarkGreen, Offset(cx - r * 0.76f, cy + r * 0.58f), Offset(cx + r * 0.42f, cy - r * 0.26f), strokeWidth = r * 0.10f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawFlowerBlossomArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.34f
        for (i in 0 until 6) {
            val a = i * (PI.toFloat() / 3f)
            drawCircle(Color(0xFFF472B6), radius = r * 0.36f, center = Offset(cx + cos(a) * r * 0.50f, cy + sin(a) * r * 0.50f))
        }
        drawCircle(GoldenYellow, radius = r * 0.32f, center = Offset(cx, cy))
    }

    private fun DrawScope.drawPalmTreeArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.62f
        val r = size.minDimension * 0.36f
        drawLine(Color(0xFF92400E), Offset(cx, cy + r * 0.68f), Offset(cx, cy - r * 0.44f), strokeWidth = r * 0.24f, cap = StrokeCap.Round)
        drawOval(FreshGreen, topLeft = Offset(cx - r * 0.88f, cy - r * 0.72f), size = Size(r * 0.92f, r * 0.38f))
        drawOval(FreshGreen, topLeft = Offset(cx - r * 0.04f, cy - r * 0.72f), size = Size(r * 0.92f, r * 0.38f))
        drawOval(DarkGreen, topLeft = Offset(cx - r * 0.44f, cy - r * 0.96f), size = Size(r * 0.88f, r * 0.36f))
    }

    private fun DrawScope.drawLightningArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.38f
        val bolt = Path().apply {
            moveTo(cx + r * 0.22f, cy - r * 0.88f)
            lineTo(cx - r * 0.42f, cy + r * 0.08f)
            lineTo(cx + r * 0.04f, cy + r * 0.08f)
            lineTo(cx - r * 0.22f, cy + r * 0.88f)
            lineTo(cx + r * 0.46f, cy - r * 0.10f)
            lineTo(cx - r * 0.02f, cy - r * 0.10f)
            close()
        }
        drawPath(bolt, GoldenYellow)
    }

    private fun DrawScope.drawWindSwirlArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.34f
        drawLine(SkyBlue, Offset(cx - r * 0.86f, cy - r * 0.28f), Offset(cx + r * 0.48f, cy - r * 0.28f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
        drawLine(SkyBlueLight, Offset(cx - r * 0.72f, cy + r * 0.18f), Offset(cx + r * 0.78f, cy + r * 0.18f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
        drawCircle(SkyBlue, radius = r * 0.18f, center = Offset(cx + r * 0.52f, cy - r * 0.42f), style = Stroke(r * 0.12f))
    }

    private fun DrawScope.drawRainbowArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.68f
        val r = size.minDimension * 0.40f
        listOf(CheerfulRed to 1.0f, WarmOrange to 0.80f, GoldenYellow to 0.62f, FreshGreen to 0.44f, DeepBlue to 0.26f).forEach { (col, k) ->
            drawArc(col, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(cx - r * k, cy - r * k), size = Size(r * 2f * k, r * 2f * k), style = Stroke(r * 0.16f, cap = StrokeCap.Round))
        }
    }

    private fun DrawScope.drawBeachArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.60f
        val r = size.minDimension * 0.38f
        drawRect(SkyBlue, topLeft = Offset(cx - r, cy - r * 0.18f), size = Size(r * 2f, r * 0.42f))
        drawRect(Color(0xFFFDE047), topLeft = Offset(cx - r, cy + r * 0.22f), size = Size(r * 2f, r * 0.50f))
        drawCircle(WarmOrange, radius = r * 0.28f, center = Offset(cx - r * 0.44f, cy - r * 0.52f))
    }

    private fun DrawScope.drawIslandArt() {
        drawSeaWavesArt()
        drawPalmTreeArt()
    }

    private fun DrawScope.drawBicycleArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.62f
        val r = size.minDimension * 0.34f
        drawCircle(DeepBlue, radius = r * 0.34f, center = Offset(cx - r * 0.56f, cy + r * 0.22f), style = Stroke(r * 0.11f))
        drawCircle(DeepBlue, radius = r * 0.34f, center = Offset(cx + r * 0.56f, cy + r * 0.22f), style = Stroke(r * 0.11f))
        drawLine(CheerfulRed, Offset(cx - r * 0.56f, cy + r * 0.22f), Offset(cx, cy - r * 0.22f), strokeWidth = r * 0.11f, cap = StrokeCap.Round)
        drawLine(CheerfulRed, Offset(cx, cy - r * 0.22f), Offset(cx + r * 0.56f, cy + r * 0.22f), strokeWidth = r * 0.11f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawBusArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.36f
        drawRoundRect(GoldenYellow, topLeft = Offset(cx - r * 0.88f, cy - r * 0.44f), size = Size(r * 1.76f, r * 0.90f), cornerRadius = CornerRadius(r * 0.20f))
        drawRoundRect(SkyBlueLight, topLeft = Offset(cx - r * 0.68f, cy - r * 0.28f), size = Size(r * 0.54f, r * 0.34f), cornerRadius = CornerRadius(r * 0.08f))
        drawRoundRect(SkyBlueLight, topLeft = Offset(cx + r * 0.10f, cy - r * 0.28f), size = Size(r * 0.54f, r * 0.34f), cornerRadius = CornerRadius(r * 0.08f))
        drawCircle(TextDark, radius = r * 0.20f, center = Offset(cx - r * 0.48f, cy + r * 0.48f))
        drawCircle(TextDark, radius = r * 0.20f, center = Offset(cx + r * 0.48f, cy + r * 0.48f))
    }

    private fun DrawScope.drawRocketArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.34f
        drawOval(WarmOrange, topLeft = Offset(cx - r * 0.22f, cy + r * 0.52f), size = Size(r * 0.44f, r * 0.44f))
        drawOval(CardWhite, topLeft = Offset(cx - r * 0.42f, cy - r * 0.78f), size = Size(r * 0.84f, r * 1.42f))
        drawCircle(SkyBlue, radius = r * 0.22f, center = Offset(cx, cy - r * 0.20f))
        drawOval(CheerfulRed, topLeft = Offset(cx - r * 0.64f, cy + r * 0.18f), size = Size(r * 0.32f, r * 0.42f))
        drawOval(CheerfulRed, topLeft = Offset(cx + r * 0.32f, cy + r * 0.18f), size = Size(r * 0.32f, r * 0.42f))
    }

    private fun DrawScope.drawSailboatArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.60f
        val r = size.minDimension * 0.36f
        val sail = Path().apply { moveTo(cx, cy - r * 0.86f); lineTo(cx + r * 0.62f, cy + r * 0.08f); lineTo(cx, cy + r * 0.08f); close() }
        drawPath(sail, CardWhite)
        drawArc(WarmOrange, startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = Offset(cx - r * 0.82f, cy - r * 0.08f), size = Size(r * 1.64f, r * 0.84f))
    }

    private fun DrawScope.drawTruckArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.36f
        drawRoundRect(DeepBlue, topLeft = Offset(cx - r * 0.86f, cy - r * 0.42f), size = Size(r * 1.12f, r * 0.80f), cornerRadius = CornerRadius(r * 0.14f))
        drawRoundRect(CheerfulRed, topLeft = Offset(cx + r * 0.26f, cy - r * 0.18f), size = Size(r * 0.62f, r * 0.56f), cornerRadius = CornerRadius(r * 0.14f))
        drawCircle(TextDark, radius = r * 0.20f, center = Offset(cx - r * 0.46f, cy + r * 0.42f))
        drawCircle(TextDark, radius = r * 0.20f, center = Offset(cx + r * 0.52f, cy + r * 0.42f))
    }

    private fun DrawScope.drawHelicopterArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.34f
        drawLine(TextDark, Offset(cx - r * 0.90f, cy - r * 0.66f), Offset(cx + r * 0.90f, cy - r * 0.66f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
        drawLine(TextDark, Offset(cx, cy - r * 0.66f), Offset(cx, cy - r * 0.36f), strokeWidth = r * 0.12f)
        drawOval(FreshGreen, topLeft = Offset(cx - r * 0.64f, cy - r * 0.42f), size = Size(r * 1.28f, r * 0.84f))
        drawCircle(SkyBlueLight, radius = r * 0.24f, center = Offset(cx + r * 0.24f, cy - r * 0.08f))
    }

    private fun DrawScope.drawSubmarineArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.34f
        drawLine(WarmOrange, Offset(cx, cy - r * 0.42f), Offset(cx, cy - r * 0.82f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
        drawOval(GoldenYellow, topLeft = Offset(cx - r * 0.86f, cy - r * 0.44f), size = Size(r * 1.72f, r * 0.88f))
        drawCircle(SkyBlue, radius = r * 0.18f, center = Offset(cx - r * 0.28f, cy))
        drawCircle(SkyBlue, radius = r * 0.18f, center = Offset(cx + r * 0.28f, cy))
    }

    private fun DrawScope.drawAmbulanceArt() {
        drawBusArt()
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.36f
        drawLine(CheerfulRed, Offset(cx, cy - r * 0.18f), Offset(cx, cy + r * 0.20f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
        drawLine(CheerfulRed, Offset(cx - r * 0.18f, cy + r * 0.01f), Offset(cx + r * 0.18f, cy + r * 0.01f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawDoorArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawRoundRect(Color(0xFF92400E), topLeft = Offset(cx - r * 0.56f, cy - r * 0.86f), size = Size(r * 1.12f, r * 1.72f), cornerRadius = CornerRadius(r * 0.16f))
        drawCircle(GoldenYellow, radius = r * 0.12f, center = Offset(cx + r * 0.32f, cy + r * 0.08f))
    }

    private fun DrawScope.drawWindowArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.34f
        drawRoundRect(SkyBlueLight, topLeft = Offset(cx - r * 0.78f, cy - r * 0.78f), size = Size(r * 1.56f, r * 1.56f), cornerRadius = CornerRadius(r * 0.14f))
        drawRoundRect(Color(0xFF78350F), topLeft = Offset(cx - r * 0.78f, cy - r * 0.78f), size = Size(r * 1.56f, r * 1.56f), cornerRadius = CornerRadius(r * 0.14f), style = Stroke(r * 0.12f))
        drawLine(Color(0xFF78350F), Offset(cx, cy - r * 0.78f), Offset(cx, cy + r * 0.78f), strokeWidth = r * 0.10f)
        drawLine(Color(0xFF78350F), Offset(cx - r * 0.78f, cy), Offset(cx + r * 0.78f, cy), strokeWidth = r * 0.10f)
    }

    private fun DrawScope.drawKeyArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.34f
        drawCircle(GoldenYellow, radius = r * 0.42f, center = Offset(cx - r * 0.44f, cy), style = Stroke(r * 0.18f))
        drawLine(GoldenYellow, Offset(cx - r * 0.04f, cy), Offset(cx + r * 0.84f, cy), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
        drawLine(GoldenYellow, Offset(cx + r * 0.52f, cy), Offset(cx + r * 0.52f, cy + r * 0.32f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
        drawLine(GoldenYellow, Offset(cx + r * 0.78f, cy), Offset(cx + r * 0.78f, cy + r * 0.32f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawBedArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.60f
        val r = size.minDimension * 0.36f
        drawRoundRect(Color(0xFF92400E), topLeft = Offset(cx - r * 0.84f, cy - r * 0.44f), size = Size(r * 0.20f, r * 0.96f), cornerRadius = CornerRadius(r * 0.06f))
        drawRoundRect(SkyBlue, topLeft = Offset(cx - r * 0.66f, cy - r * 0.10f), size = Size(r * 1.48f, r * 0.48f), cornerRadius = CornerRadius(r * 0.12f))
        drawRoundRect(CardWhite, topLeft = Offset(cx - r * 0.60f, cy - r * 0.24f), size = Size(r * 0.44f, r * 0.24f), cornerRadius = CornerRadius(r * 0.08f))
    }

    private fun DrawScope.drawChairArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.34f
        drawLine(Color(0xFF92400E), Offset(cx - r * 0.44f, cy - r * 0.76f), Offset(cx - r * 0.44f, cy + r * 0.74f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
        drawLine(Color(0xFF92400E), Offset(cx - r * 0.44f, cy + r * 0.12f), Offset(cx + r * 0.48f, cy + r * 0.12f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
        drawLine(Color(0xFF92400E), Offset(cx + r * 0.44f, cy + r * 0.12f), Offset(cx + r * 0.44f, cy + r * 0.74f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawTableArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.36f
        drawRoundRect(Color(0xFFD97706), topLeft = Offset(cx - r * 0.86f, cy - r * 0.28f), size = Size(r * 1.72f, r * 0.24f), cornerRadius = CornerRadius(r * 0.08f))
        drawLine(Color(0xFF92400E), Offset(cx - r * 0.64f, cy - r * 0.06f), Offset(cx - r * 0.64f, cy + r * 0.68f), strokeWidth = r * 0.15f, cap = StrokeCap.Round)
        drawLine(Color(0xFF92400E), Offset(cx + r * 0.64f, cy - r * 0.06f), Offset(cx + r * 0.64f, cy + r * 0.68f), strokeWidth = r * 0.15f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawLightBulbArt(isSunburst: Boolean) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.48f
        val r = size.minDimension * 0.34f
        if (isSunburst) {
            for (i in 0 until 8) {
                val a = i * (PI.toFloat() / 4f)
                drawLine(GoldenYellow, Offset(cx + cos(a) * r * 0.66f, cy + sin(a) * r * 0.66f), Offset(cx + cos(a) * r * 0.98f, cy + sin(a) * r * 0.98f), strokeWidth = r * 0.10f, cap = StrokeCap.Round)
            }
        }
        drawCircle(GoldenYellow, radius = r * 0.54f, center = Offset(cx, cy))
        drawRoundRect(Color(0xFF64748B), topLeft = Offset(cx - r * 0.26f, cy + r * 0.46f), size = Size(r * 0.52f, r * 0.34f), cornerRadius = CornerRadius(r * 0.10f))
    }

    private fun DrawScope.drawClockArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.36f
        drawCircle(CardWhite, radius = r * 0.88f, center = Offset(cx, cy))
        drawCircle(DeepBlue, radius = r * 0.88f, center = Offset(cx, cy), style = Stroke(r * 0.14f))
        drawLine(TextDark, Offset(cx, cy), Offset(cx, cy - r * 0.48f), strokeWidth = r * 0.10f, cap = StrokeCap.Round)
        drawLine(CheerfulRed, Offset(cx, cy), Offset(cx + r * 0.38f, cy), strokeWidth = r * 0.09f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawSoccerBallArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = size.minDimension * 0.38f
        drawCircle(CardWhite, radius = r, center = Offset(cx, cy))
        drawCircle(TextDark, radius = r, center = Offset(cx, cy), style = Stroke(r * 0.09f))
        drawCircle(TextDark, radius = r * 0.26f, center = Offset(cx, cy))
        drawCircle(TextDark, radius = r * 0.16f, center = Offset(cx - r * 0.58f, cy - r * 0.28f))
        drawCircle(TextDark, radius = r * 0.16f, center = Offset(cx + r * 0.58f, cy - r * 0.28f))
    }

    private fun DrawScope.drawTeddyToyArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawCircle(Color(0xFFB45309), radius = r * 0.28f, center = Offset(cx - r * 0.52f, cy - r * 0.54f))
        drawCircle(Color(0xFFB45309), radius = r * 0.28f, center = Offset(cx + r * 0.52f, cy - r * 0.54f))
        drawCircle(Color(0xFFD97706), radius = r * 0.66f, center = Offset(cx, cy))
        drawCircle(Color(0xFFFEF3C7), radius = r * 0.30f, center = Offset(cx, cy + r * 0.18f))
        drawCircle(TextDark, radius = r * 0.08f, center = Offset(cx - r * 0.24f, cy - r * 0.12f))
        drawCircle(TextDark, radius = r * 0.08f, center = Offset(cx + r * 0.24f, cy - r * 0.12f))
        drawCircle(TextDark, radius = r * 0.10f, center = Offset(cx, cy + r * 0.10f))
    }

    private fun DrawScope.drawKiteArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.44f
        val r = size.minDimension * 0.34f
        val diamond = Path().apply {
            moveTo(cx, cy - r * 0.78f); lineTo(cx + r * 0.62f, cy)
            lineTo(cx, cy + r * 0.78f); lineTo(cx - r * 0.62f, cy); close()
        }
        drawPath(diamond, CheerfulRed)
        drawLine(GoldenYellow, Offset(cx, cy - r * 0.78f), Offset(cx, cy + r * 0.78f), strokeWidth = r * 0.09f)
        drawLine(GoldenYellow, Offset(cx - r * 0.62f, cy), Offset(cx + r * 0.62f, cy), strokeWidth = r * 0.09f)
        drawLine(DeepBlue, Offset(cx, cy + r * 0.78f), Offset(cx + r * 0.24f, cy + r * 1.32f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawRoyalCrownArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.36f
        val crown = Path().apply {
            moveTo(cx - r * 0.80f, cy + r * 0.44f)
            lineTo(cx - r * 0.86f, cy - r * 0.44f)
            lineTo(cx - r * 0.36f, cy - r * 0.04f)
            lineTo(cx, cy - r * 0.64f)
            lineTo(cx + r * 0.36f, cy - r * 0.04f)
            lineTo(cx + r * 0.86f, cy - r * 0.44f)
            lineTo(cx + r * 0.80f, cy + r * 0.44f)
            close()
        }
        drawPath(crown, GoldenYellow)
        drawCircle(CheerfulRed, radius = r * 0.13f, center = Offset(cx, cy + r * 0.08f))
    }

    private fun DrawScope.drawTentArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.36f
        val tri = Path().apply { moveTo(cx, cy - r * 0.76f); lineTo(cx + r * 0.90f, cy + r * 0.58f); lineTo(cx - r * 0.90f, cy + r * 0.58f); close() }
        drawPath(tri, WarmOrange)
        val door = Path().apply { moveTo(cx, cy - r * 0.04f); lineTo(cx + r * 0.28f, cy + r * 0.58f); lineTo(cx - r * 0.28f, cy + r * 0.58f); close() }
        drawPath(door, Color(0xFF7C2D12))
    }

    private fun DrawScope.drawEnvelopeArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.36f
        drawRoundRect(CardWhite, topLeft = Offset(cx - r * 0.86f, cy - r * 0.54f), size = Size(r * 1.72f, r * 1.08f), cornerRadius = CornerRadius(r * 0.14f))
        drawRoundRect(DeepBlue, topLeft = Offset(cx - r * 0.86f, cy - r * 0.54f), size = Size(r * 1.72f, r * 1.08f), cornerRadius = CornerRadius(r * 0.14f), style = Stroke(r * 0.09f))
        drawLine(DeepBlue, Offset(cx - r * 0.80f, cy - r * 0.48f), Offset(cx, cy + r * 0.08f), strokeWidth = r * 0.08f)
        drawLine(DeepBlue, Offset(cx + r * 0.80f, cy - r * 0.48f), Offset(cx, cy + r * 0.08f), strokeWidth = r * 0.08f)
    }

    private fun DrawScope.drawChalkboardArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.36f
        drawRoundRect(DarkGreen, topLeft = Offset(cx - r * 0.88f, cy - r * 0.58f), size = Size(r * 1.76f, r * 1.16f), cornerRadius = CornerRadius(r * 0.14f))
        drawRoundRect(Color(0xFF92400E), topLeft = Offset(cx - r * 0.88f, cy - r * 0.58f), size = Size(r * 1.76f, r * 1.16f), cornerRadius = CornerRadius(r * 0.14f), style = Stroke(r * 0.12f))
    }

    private fun DrawScope.drawRulerArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.36f
        drawRoundRect(GoldenYellow, topLeft = Offset(cx - r * 0.88f, cy - r * 0.30f), size = Size(r * 1.76f, r * 0.60f), cornerRadius = CornerRadius(r * 0.10f))
        for (i in -3..3) {
            drawLine(TextDark, Offset(cx + i * r * 0.22f, cy - r * 0.30f), Offset(cx + i * r * 0.22f, cy - r * 0.06f), strokeWidth = r * 0.06f)
        }
    }

    private fun DrawScope.drawScissorsArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawCircle(CheerfulRed, radius = r * 0.26f, center = Offset(cx - r * 0.44f, cy + r * 0.44f), style = Stroke(r * 0.12f))
        drawCircle(CheerfulRed, radius = r * 0.26f, center = Offset(cx + r * 0.44f, cy + r * 0.44f), style = Stroke(r * 0.12f))
        drawLine(Color(0xFF64748B), Offset(cx - r * 0.30f, cy + r * 0.20f), Offset(cx + r * 0.36f, cy - r * 0.76f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
        drawLine(Color(0xFF64748B), Offset(cx + r * 0.30f, cy + r * 0.20f), Offset(cx - r * 0.36f, cy - r * 0.76f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawEraserArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawRoundRect(Color(0xFFFDA4AF), topLeft = Offset(cx - r * 0.72f, cy - r * 0.40f), size = Size(r * 0.90f, r * 0.80f), cornerRadius = CornerRadius(r * 0.14f))
        drawRoundRect(SkyBlue, topLeft = Offset(cx, cy - r * 0.40f), size = Size(r * 0.72f, r * 0.80f), cornerRadius = CornerRadius(r * 0.14f))
    }

    private fun DrawScope.drawBellArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawCircle(GoldenYellow, radius = r * 0.58f, center = Offset(cx, cy - r * 0.08f))
        drawRoundRect(GoldenYellow, topLeft = Offset(cx - r * 0.74f, cy + r * 0.22f), size = Size(r * 1.48f, r * 0.28f), cornerRadius = CornerRadius(r * 0.14f))
        drawCircle(WarmOrange, radius = r * 0.18f, center = Offset(cx, cy + r * 0.60f))
    }

    private fun DrawScope.drawLaptopArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.36f
        drawRoundRect(DeepBlue, topLeft = Offset(cx - r * 0.74f, cy - r * 0.58f), size = Size(r * 1.48f, r * 0.96f), cornerRadius = CornerRadius(r * 0.12f))
        drawRoundRect(SkyBlueLight, topLeft = Offset(cx - r * 0.60f, cy - r * 0.44f), size = Size(r * 1.20f, r * 0.68f), cornerRadius = CornerRadius(r * 0.08f))
        drawRoundRect(Color(0xFF94A3B8), topLeft = Offset(cx - r * 0.90f, cy + r * 0.38f), size = Size(r * 1.80f, r * 0.22f), cornerRadius = CornerRadius(r * 0.08f))
    }

    private fun DrawScope.drawDressArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        val skirt = Path().apply {
            moveTo(cx - r * 0.36f, cy - r * 0.58f); lineTo(cx + r * 0.36f, cy - r * 0.58f)
            lineTo(cx + r * 0.76f, cy + r * 0.74f); lineTo(cx - r * 0.76f, cy + r * 0.74f); close()
        }
        drawPath(skirt, Color(0xFFEC4899))
    }

    private fun DrawScope.drawPantsArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawRoundRect(DeepBlue, topLeft = Offset(cx - r * 0.54f, cy - r * 0.68f), size = Size(r * 1.08f, r * 0.54f), cornerRadius = CornerRadius(r * 0.10f))
        drawRoundRect(DeepBlue, topLeft = Offset(cx - r * 0.54f, cy - r * 0.26f), size = Size(r * 0.46f, r * 1.0f), cornerRadius = CornerRadius(r * 0.12f))
        drawRoundRect(DeepBlue, topLeft = Offset(cx + r * 0.08f, cy - r * 0.26f), size = Size(r * 0.46f, r * 1.0f), cornerRadius = CornerRadius(r * 0.12f))
    }

    private fun DrawScope.drawSockArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawRoundRect(WarmOrange, topLeft = Offset(cx - r * 0.36f, cy - r * 0.70f), size = Size(r * 0.56f, r * 1.12f), cornerRadius = CornerRadius(r * 0.18f))
        drawRoundRect(WarmOrange, topLeft = Offset(cx - r * 0.36f, cy + r * 0.16f), size = Size(r * 0.92f, r * 0.48f), cornerRadius = CornerRadius(r * 0.22f))
    }

    private fun DrawScope.drawCoatArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawRoundRect(Color(0xFF0D9488), topLeft = Offset(cx - r * 0.66f, cy - r * 0.62f), size = Size(r * 1.32f, r * 1.32f), cornerRadius = CornerRadius(r * 0.22f))
        drawLine(CardWhite, Offset(cx, cy - r * 0.60f), Offset(cx, cy + r * 0.66f), strokeWidth = r * 0.08f)
    }

    private fun DrawScope.drawGlassesArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.34f
        drawCircle(SkyBlueLight, radius = r * 0.38f, center = Offset(cx - r * 0.46f, cy))
        drawCircle(SkyBlueLight, radius = r * 0.38f, center = Offset(cx + r * 0.46f, cy))
        drawCircle(DeepPurple, radius = r * 0.38f, center = Offset(cx - r * 0.46f, cy), style = Stroke(r * 0.11f))
        drawCircle(DeepPurple, radius = r * 0.38f, center = Offset(cx + r * 0.46f, cy), style = Stroke(r * 0.11f))
        drawLine(DeepPurple, Offset(cx - r * 0.08f, cy), Offset(cx + r * 0.08f, cy), strokeWidth = r * 0.11f)
    }

    private fun DrawScope.drawEyeArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.36f
        drawOval(CardWhite, topLeft = Offset(cx - r * 0.90f, cy - r * 0.48f), size = Size(r * 1.80f, r * 0.96f))
        drawOval(DeepBlue, topLeft = Offset(cx - r * 0.90f, cy - r * 0.48f), size = Size(r * 1.80f, r * 0.96f), style = Stroke(r * 0.10f))
        drawCircle(DeepBlue, radius = r * 0.34f, center = Offset(cx, cy))
        drawCircle(TextDark, radius = r * 0.16f, center = Offset(cx, cy))
        drawCircle(CardWhite, radius = r * 0.07f, center = Offset(cx - r * 0.10f, cy - r * 0.10f))
    }

    private fun DrawScope.drawEarArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.34f
        drawOval(Color(0xFFFDBA74), topLeft = Offset(cx - r * 0.54f, cy - r * 0.74f), size = Size(r * 1.08f, r * 1.48f))
        drawArc(Color(0xFF9A3412), startAngle = 220f, sweepAngle = 220f, useCenter = false, topLeft = Offset(cx - r * 0.30f, cy - r * 0.42f), size = Size(r * 0.60f, r * 0.84f), style = Stroke(r * 0.10f, cap = StrokeCap.Round))
    }

    private fun DrawScope.drawNoseArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawLine(Color(0xFFEA580C), Offset(cx, cy - r * 0.62f), Offset(cx + r * 0.24f, cy + r * 0.32f), strokeWidth = r * 0.20f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFDBA74), radius = r * 0.24f, center = Offset(cx + r * 0.08f, cy + r * 0.36f))
    }

    private fun DrawScope.drawMouthSmileArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.50f
        val r = size.minDimension * 0.36f
        drawArc(CheerfulRed, startAngle = 10f, sweepAngle = 160f, useCenter = false, topLeft = Offset(cx - r * 0.76f, cy - r * 0.42f), size = Size(r * 1.52f, r * 0.98f), style = Stroke(r * 0.20f, cap = StrokeCap.Round))
    }

    private fun DrawScope.drawFootArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawOval(Color(0xFFFDBA74), topLeft = Offset(cx - r * 0.44f, cy - r * 0.28f), size = Size(r * 0.88f, r * 1.06f))
        for (i in -2..2) {
            drawCircle(Color(0xFFFDBA74), radius = r * 0.12f, center = Offset(cx + i * r * 0.20f, cy - r * 0.52f))
        }
    }

    private fun DrawScope.drawHairCombArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        drawRoundRect(DeepPurple, topLeft = Offset(cx - r * 0.84f, cy - r * 0.42f), size = Size(r * 1.68f, r * 0.34f), cornerRadius = CornerRadius(r * 0.12f))
        for (i in -3..3) {
            drawLine(DeepPurple, Offset(cx + i * r * 0.22f, cy - r * 0.10f), Offset(cx + i * r * 0.22f, cy + r * 0.54f), strokeWidth = r * 0.09f, cap = StrokeCap.Round)
        }
    }

    private fun DrawScope.drawDrumArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.36f
        drawRoundRect(CheerfulRed, topLeft = Offset(cx - r * 0.76f, cy - r * 0.32f), size = Size(r * 1.52f, r * 0.90f), cornerRadius = CornerRadius(r * 0.18f))
        drawOval(Color(0xFFFEF3C7), topLeft = Offset(cx - r * 0.76f, cy - r * 0.54f), size = Size(r * 1.52f, r * 0.44f))
    }

    private fun DrawScope.drawPillowArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.36f
        drawRoundRect(SkyBlueLight, topLeft = Offset(cx - r * 0.84f, cy - r * 0.52f), size = Size(r * 1.68f, r * 1.04f), cornerRadius = CornerRadius(r * 0.36f))
        drawRoundRect(SkyBlue, topLeft = Offset(cx - r * 0.84f, cy - r * 0.52f), size = Size(r * 1.68f, r * 1.04f), cornerRadius = CornerRadius(r * 0.36f), style = Stroke(r * 0.08f))
    }

    private fun DrawScope.drawMirrorArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.34f
        drawOval(SkyBlueLight, topLeft = Offset(cx - r * 0.54f, cy - r * 0.76f), size = Size(r * 1.08f, r * 1.48f))
        drawOval(ButtonGoldTop, topLeft = Offset(cx - r * 0.54f, cy - r * 0.76f), size = Size(r * 1.08f, r * 1.48f), style = Stroke(r * 0.14f))
        drawLine(CardWhite, Offset(cx - r * 0.24f, cy - r * 0.36f), Offset(cx + r * 0.18f, cy - r * 0.06f), strokeWidth = r * 0.10f, cap = StrokeCap.Round)
    }

    private fun DrawScope.drawTreasureBoxArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.56f
        val r = size.minDimension * 0.36f
        drawRoundRect(Color(0xFF92400E), topLeft = Offset(cx - r * 0.78f, cy - r * 0.34f), size = Size(r * 1.56f, r * 0.94f), cornerRadius = CornerRadius(r * 0.16f))
        drawRoundRect(GoldenYellow, topLeft = Offset(cx - r * 0.78f, cy - r * 0.04f), size = Size(r * 1.56f, r * 0.18f), cornerRadius = CornerRadius(r * 0.06f))
        drawCircle(ButtonGoldShadow, radius = r * 0.14f, center = Offset(cx, cy + r * 0.06f))
    }

    private fun DrawScope.drawCastleArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.36f
        drawRoundRect(Color(0xFFE2E8F0), topLeft = Offset(cx - r * 0.76f, cy - r * 0.36f), size = Size(r * 1.52f, r * 0.96f), cornerRadius = CornerRadius(r * 0.12f))
        drawRoundRect(DeepPurple, topLeft = Offset(cx - r * 0.76f, cy - r * 0.64f), size = Size(r * 0.36f, r * 0.34f), cornerRadius = CornerRadius(r * 0.06f))
        drawRoundRect(DeepPurple, topLeft = Offset(cx + r * 0.40f, cy - r * 0.64f), size = Size(r * 0.36f, r * 0.34f), cornerRadius = CornerRadius(r * 0.06f))
        drawRoundRect(Color(0xFF92400E), topLeft = Offset(cx - r * 0.22f, cy + r * 0.06f), size = Size(r * 0.44f, r * 0.54f), cornerRadius = CornerRadius(r * 0.18f))
    }

    private fun DrawScope.drawBridgeArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.58f
        val r = size.minDimension * 0.38f
        drawArc(Color(0xFF92400E), startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(cx - r * 0.90f, cy - r * 0.36f), size = Size(r * 1.80f, r * 0.94f), style = Stroke(r * 0.20f, cap = StrokeCap.Round))
        drawRect(SkyBlue, topLeft = Offset(cx - r, cy + r * 0.32f), size = Size(r * 2f, r * 0.36f))
    }

    private fun DrawScope.drawFluffyTailArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.54f
        val r = size.minDimension * 0.34f
        val p = Path().apply {
            moveTo(cx - r * 0.64f, cy + r * 0.52f)
            quadraticTo(cx - r * 0.20f, cy - r * 0.78f, cx + r * 0.64f, cy - r * 0.44f)
            quadraticTo(cx + r * 0.52f, cy + r * 0.54f, cx - r * 0.64f, cy + r * 0.52f)
            close()
        }
        drawPath(p, WarmOrange)
        drawCircle(CardWhite, radius = r * 0.22f, center = Offset(cx + r * 0.48f, cy - r * 0.32f))
    }

    private fun DrawScope.drawFeatherArt() {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * 0.36f
        val quill = Path().apply {
            moveTo(cx - r * 0.68f, cy + r * 0.68f)
            quadraticTo(cx - r * 0.22f, cy - r * 0.76f, cx + r * 0.68f, cy - r * 0.68f)
            quadraticTo(cx + r * 0.44f, cy + r * 0.36f, cx - r * 0.68f, cy + r * 0.68f)
            close()
        }
        drawPath(quill, Brush.linearGradient(listOf(SkyBlue, DeepPurple)))
        drawLine(CardWhite, Offset(cx - r * 0.74f, cy + r * 0.74f), Offset(cx + r * 0.54f, cy - r * 0.54f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
    }
}
