package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.example.data.model.ArabicCurriculum
import com.example.handwriting.ArabicHandwritingCatalog
import com.example.handwriting.HandwritingCanvasGeometry
import com.example.ui.screens.LetterTracingScreen
import com.example.ui.theme.LocalAnimationsActive
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LetterTracingCanvasRobolectricTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun replayInFreeWritingMarksAssistanceAndRestoreDoesNotRecordSameInkTwice() {
        val attempts = mutableListOf<Int>()
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            CompositionLocalProvider(LocalAnimationsActive provides false) {
                LetterTracingScreen(
                    letterIndex = ArabicCurriculum.letters.indexOfFirst { it.char == "ب" },
                    stars = 0,
                    onNavigateBack = {},
                    onRecordHandwritingAttempt = { _, _, assistance -> attempts.add(assistance) },
                    onSpeak = {}
                )
            }
        }
        compose.onNodeWithTag("tracing_stage_4").performClick()
        compose.onNodeWithTag("tracing_demo_button").performClick()
        compose.onNodeWithTag("tracing_canvas").performTouchInput { down(center); up() }
        compose.onNodeWithTag("tracing_verify_button").performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithTag("tracing_verify_button").performClick()
        compose.runOnIdle { assertEquals(listOf(1), attempts) }
    }

    @Test
    fun cancelledInkIsDiscardedAndCompletedInkSurvivesResizeAndSavedState() {
        var recorded = 0
        val compact = mutableStateOf(false)
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            CompositionLocalProvider(LocalAnimationsActive provides false) {
                Box(Modifier.size(if (compact.value) 294.dp else 340.dp, 610.dp)) {
                    LetterTracingScreen(
                        letterIndex = ArabicCurriculum.letters.indexOfFirst { it.char == "ب" },
                        stars = 0,
                        onNavigateBack = {},
                        onRecordHandwritingAttempt = { _, _, _ -> recorded++ },
                        onSpeak = {}
                    )
                }
            }
        }
        compose.onNodeWithTag("tracing_start_stage2_button").performClick()
        val canvas = compose.onNodeWithTag("tracing_canvas")
        val undo = compose.onNodeWithTag("tracing_undo_button")
        canvas.performTouchInput {
            down(center)
            moveTo(center + Offset(20f, 12f))
            cancel()
        }
        undo.assertIsNotEnabled()
        canvas.performTouchInput {
            down(center)
            up()
        }
        compose.onNodeWithTag("tracing_guide_1").assertExists()
        undo.assertIsEnabled()
        compose.onNodeWithTag("tracing_clear_button").performClick()
        canvas.performTouchInput {
            val geometry = HandwritingCanvasGeometry(width.toFloat(), height.toFloat())
            val body = ArabicHandwritingCatalog.getSpec("ب").strokes.first().points
            val positions = body.map { Offset(geometry.x(it.x), geometry.y(it.y)) }
            down(positions.first())
            down(1, center)
            moveTo(1, center + Offset(24f, 36f))
            up(1)
            positions.drop(1).forEach { moveTo(it) }
            up()
        }
        compose.onNodeWithTag("tracing_guide_2").assertExists()
        compose.runOnIdle { compact.value = true }
        restoration.emulateSavedInstanceStateRestore()
        undo.assertIsEnabled()
        compose.onNodeWithTag("tracing_guide_2").assertExists()
        compose.runOnIdle { assertEquals(0, recorded) }
    }
}
