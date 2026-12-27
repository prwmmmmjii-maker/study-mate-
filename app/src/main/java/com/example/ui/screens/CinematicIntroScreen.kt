package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.MonochromeBackdrop
import com.example.ui.components.StudyMateLogo
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * First-opening cinematic introduction:
 * pure black silence -> subtle white particle light -> StudyMate logo reveal ->
 * character-by-character tagline -> graceful transition into Login.
 */
@Composable
fun CinematicIntroScreen(
    onIntroComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tagline = stringResource(R.string.intro_tagline)

    val backdropIntensity = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.84f) }
    val logoTranslationY = remember { Animatable(18f) }
    val haloProgress = remember { Animatable(0f) }
    val progressLine = remember { Animatable(0f) }
    val skipHintAlpha = remember { Animatable(0f) }
    var visibleCharCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        // 1. Brief pure-black opening moment before subtle light emerges
        delay(280L)

        // 2. Fade in subtle grayscale particle field & breathing ambient light
        launch {
            backdropIntensity.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1_100, easing = FastOutSlowInEasing)
            )
        }

        delay(260L)

        // 3. Reveal StudyMate logo with controlled scale, opacity, and subtle expanding hairline ring
        launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
            )
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1_050, easing = FastOutSlowInEasing)
            )
        }
        launch {
            logoTranslationY.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
            )
        }
        launch {
            haloProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1_300, easing = FastOutSlowInEasing)
            )
        }
        launch {
            skipHintAlpha.animateTo(
                targetValue = 0.72f,
                animationSpec = tween(durationMillis = 700, delayMillis = 600)
            )
        }

        delay(820L)

        // 4. Progress hairline and character-by-character tagline reveal
        launch {
            progressLine.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1_900, easing = LinearEasing)
            )
        }

        for (i in 1..tagline.length) {
            visibleCharCount = i
            delay(46L)
        }

        // 5. Intentional pause so the message settles, then advance to Login
        delay(950L)
        onIntroComplete()
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = stringResource(R.string.intro_skip_hint),
                onClick = onIntroComplete
            )
            .testTag("cinematic_intro_screen")
    ) {
        MonochromeBackdrop(
            intensity = backdropIntensity.value,
            showGeometry = false,
            focusCenterYFraction = 0.45f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1.2f))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(168.dp)
            ) {
                // Single whisper-thin expanding monochrome ring on logo arrival
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val p = haloProgress.value
                    if (p > 0f) {
                        val radius = (size.minDimension * 0.30f) + (size.minDimension * 0.22f * p)
                        val alpha = (1f - p * 0.72f) * 0.22f
                        drawCircle(
                            color = PureWhite.copy(alpha = alpha),
                            radius = radius,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }

                StudyMateLogo(
                    size = 92.dp,
                    modifier = Modifier.graphicsLayer {
                        alpha = logoAlpha.value
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        translationY = logoTranslationY.value * density
                    }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Fixed-height container avoids vertical jump while characters appear
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                contentAlignment = Alignment.Center
            ) {
                val revealed = tagline.take(visibleCharCount)
                Text(
                    text = revealed,
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite.copy(alpha = 0.94f),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Razor-thin monochrome reveal progress bar
            Canvas(
                modifier = Modifier
                    .width(96.dp)
                    .height(2.dp)
            ) {
                val y = size.height / 2f
                drawLine(
                    color = PureWhite.copy(alpha = 0.14f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = PureWhite.copy(alpha = 0.85f),
                    start = Offset(0f, y),
                    end = Offset(size.width * progressLine.value, y),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            Spacer(modifier = Modifier.weight(1.1f))

            Text(
                text = stringResource(R.string.intro_skip_hint).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MutedText.copy(alpha = skipHintAlpha.value),
                modifier = Modifier
                    .padding(bottom = 28.dp)
                    .graphicsLayer { alpha = skipHintAlpha.value }
            )
        }
    }
}
