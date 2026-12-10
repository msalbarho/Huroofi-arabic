package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.CharacterCompanion

/**
 * Educational pose shown beside instruction or feedback.
 * Face crops stay on [HuroofiMascot]; this figure is never clipped to a circle.
 */
enum class CharacterPose {
    WELCOME,
    THINKING,
    EXPLAINING,
    ENCOURAGING,
    SUCCESS,
    HELPING,
    READING,
    WRITING
}

/**
 * Where a pose is being shown. Screens pass the moment; they do not pick a file.
 * Success is only returned for a correct or completed moment.
 */
enum class LearningMoment {
    EXERCISE,
    INSTRUCTION,
    READING,
    WRITING,
    RETRY,
    ACHIEVEMENT
}

val LocalSelectedCompanion = compositionLocalOf { CharacterCompanion.BOY }

fun characterPoseFor(moment: LearningMoment, mood: MascotMood): CharacterPose = when (moment) {
    LearningMoment.ACHIEVEMENT -> CharacterPose.SUCCESS
    LearningMoment.RETRY -> CharacterPose.HELPING
    LearningMoment.WRITING -> when (mood) {
        MascotMood.CELEBRATING, MascotMood.CLAPPING, MascotMood.JUMPING -> CharacterPose.SUCCESS
        else -> CharacterPose.WRITING
    }
    LearningMoment.READING -> when (mood) {
        MascotMood.CELEBRATING, MascotMood.CLAPPING, MascotMood.JUMPING -> CharacterPose.SUCCESS
        MascotMood.ENCOURAGING, MascotMood.HINTING -> CharacterPose.HELPING
        MascotMood.TALKING -> CharacterPose.EXPLAINING
        MascotMood.THINKING -> CharacterPose.THINKING
        else -> CharacterPose.READING
    }
    LearningMoment.INSTRUCTION -> when (mood) {
        MascotMood.CELEBRATING, MascotMood.CLAPPING, MascotMood.JUMPING -> CharacterPose.SUCCESS
        MascotMood.ENCOURAGING -> CharacterPose.ENCOURAGING
        else -> CharacterPose.EXPLAINING
    }
    LearningMoment.EXERCISE -> when (mood) {
        MascotMood.CELEBRATING, MascotMood.CLAPPING, MascotMood.JUMPING -> CharacterPose.SUCCESS
        MascotMood.ENCOURAGING, MascotMood.HINTING -> CharacterPose.HELPING
        MascotMood.TALKING -> CharacterPose.EXPLAINING
        else -> CharacterPose.THINKING
    }
}

/**
 * Zaid, Sara, and Robo each use their accepted pose set.
 */
fun characterPoseDrawable(companion: CharacterCompanion, pose: CharacterPose): Int = when (companion) {
    CharacterCompanion.BOY -> when (pose) {
        CharacterPose.WELCOME -> R.drawable.img_zaid_welcome_full
        CharacterPose.THINKING -> R.drawable.img_zaid_thinking
        CharacterPose.EXPLAINING -> R.drawable.img_zaid_explaining
        CharacterPose.ENCOURAGING -> R.drawable.img_zaid_encouraging
        CharacterPose.SUCCESS -> R.drawable.img_zaid_success
        CharacterPose.HELPING -> R.drawable.img_zaid_helping
        CharacterPose.READING -> R.drawable.img_zaid_reading
        CharacterPose.WRITING -> R.drawable.img_zaid_writing
    }
    CharacterCompanion.GIRL -> when (pose) {
        CharacterPose.WELCOME -> R.drawable.img_sara_welcome_full
        CharacterPose.THINKING -> R.drawable.img_sara_thinking
        CharacterPose.EXPLAINING -> R.drawable.img_sara_explaining
        CharacterPose.ENCOURAGING -> R.drawable.img_sara_encouraging
        CharacterPose.SUCCESS -> R.drawable.img_sara_success
        CharacterPose.HELPING -> R.drawable.img_sara_helping
        CharacterPose.READING -> R.drawable.img_sara_reading
        CharacterPose.WRITING -> R.drawable.img_sara_writing
    }
    CharacterCompanion.ROBOT -> when (pose) {
        CharacterPose.WELCOME -> R.drawable.img_robo_welcome_full
        CharacterPose.THINKING -> R.drawable.img_robo_thinking
        CharacterPose.EXPLAINING -> R.drawable.img_robo_explaining
        CharacterPose.ENCOURAGING -> R.drawable.img_robo_encouraging
        CharacterPose.SUCCESS -> R.drawable.img_robo_success
        CharacterPose.HELPING -> R.drawable.img_robo_helping
        CharacterPose.READING -> R.drawable.img_robo_reading
        CharacterPose.WRITING -> R.drawable.img_robo_writing
    }
}

@Composable
fun HuroofiPoseFigure(
    moment: LearningMoment,
    mood: MascotMood,
    modifier: Modifier = Modifier,
    companion: CharacterCompanion = LocalSelectedCompanion.current,
    height: Dp = 108.dp,
    onClick: (() -> Unit)? = null
) {
    val pose = characterPoseFor(moment, mood)
    val description = "${companion.arabicName} — ${pose.name}"
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(characterPoseDrawable(companion, pose))
            .crossfade(false)
            .build(),
        contentDescription = description,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .height(height)
            .width(height * 0.72f)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    )
}
