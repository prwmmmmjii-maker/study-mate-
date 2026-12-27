package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.auth.AuthNotice
import com.example.data.auth.SignInPhase
import com.example.ui.components.AuthStatusBanner
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.MonochromeBackdrop
import com.example.ui.components.StudyMateLogo
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Primary StudyMate Google-only authentication screen.
 * Strictly monochrome (#000000 / #FFFFFF / grayscale) with staggered motion choreography.
 */
@Composable
fun LoginScreen(
    notice: AuthNotice?,
    isSigningIn: Boolean,
    signInPhase: SignInPhase?,
    onGoogleSignInClick: () -> Unit,
    onDismissNotice: () -> Unit,
    onOpenTerms: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Staggered entrance animatables
    val eyebrowAlpha = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.90f) }
    val headingAlpha = remember { Animatable(0f) }
    val headingOffsetY = remember { Animatable(24f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val subtitleOffsetY = remember { Animatable(20f) }
    val buttonAlpha = remember { Animatable(0f) }
    val buttonOffsetY = remember { Animatable(48f) }
    val footerAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            eyebrowAlpha.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        }
        launch {
            delay(80L)
            logoAlpha.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
        launch {
            delay(80L)
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            delay(210L)
            headingAlpha.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        }
        launch {
            delay(210L)
            headingOffsetY.animateTo(0f, tween(680, easing = FastOutSlowInEasing))
        }
        launch {
            delay(320L)
            subtitleAlpha.animateTo(1f, tween(580, easing = FastOutSlowInEasing))
        }
        launch {
            delay(320L)
            subtitleOffsetY.animateTo(0f, tween(640, easing = FastOutSlowInEasing))
        }
        launch {
            delay(430L)
            buttonAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
        launch {
            delay(430L)
            buttonOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.86f,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            delay(560L)
            footerAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
            .testTag("login_screen"),
        contentAlignment = Alignment.Center
    ) {
        MonochromeBackdrop(
            intensity = 1f,
            showGeometry = true,
            focusCenterYFraction = 0.30f
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            val minViewportHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = minViewportHeight)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Minimal eyebrow indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .padding(top = 12.dp)
                        .graphicsLayer { alpha = eyebrowAlpha.value }
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(PureWhite.copy(alpha = 0.78f))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.login_eyebrow),
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryText
                    )
                }

                // Centered hero emblem + staggered welcome typography
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CardSurface.copy(alpha = 0.62f),
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier
                            .size(120.dp)
                            .graphicsLayer {
                                alpha = logoAlpha.value
                                scaleX = logoScale.value
                                scaleY = logoScale.value
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            StudyMateLogo(size = 70.dp)
                        }
                    }

                    Spacer(modifier = Modifier.height(34.dp))

                    Text(
                        text = stringResource(R.string.login_heading),
                        style = MaterialTheme.typography.displayLarge,
                        color = PureWhite,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = headingAlpha.value
                                translationY = headingOffsetY.value * density
                            }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.login_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = SecondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .widthIn(max = 320.dp)
                            .graphicsLayer {
                                alpha = subtitleAlpha.value
                                translationY = subtitleOffsetY.value * density
                            }
                    )
                }

                // Bottom-anchored status banner + Google Sign-In button + Terms footer
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedVisibility(
                        visible = notice != null && !isSigningIn,
                        enter = fadeIn(tween(240)) + expandVertically(tween(260)),
                        exit = fadeOut(tween(180)) + shrinkVertically(tween(200))
                    ) {
                        if (notice != null) {
                            Column {
                                AuthStatusBanner(
                                    notice = notice,
                                    onRetry = onGoogleSignInClick,
                                    onDismiss = onDismissNotice
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = buttonAlpha.value
                                translationY = buttonOffsetY.value * density
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = BorderSubtle,
                                thickness = 1.dp
                            )
                            Text(
                                text = stringResource(R.string.login_method_caption),
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedText,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = BorderSubtle,
                                thickness = 1.dp
                            )
                        }

                        GoogleSignInButton(
                            isLoading = isSigningIn,
                            loadingPhase = signInPhase,
                            onClick = onGoogleSignInClick
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Minimal legal footer with >= 48.dp touch target opening the monochrome Terms sheet
                    val footerText = buildAnnotatedString {
                        append(stringResource(R.string.login_footer_prefix))
                        withStyle(
                            SpanStyle(
                                color = PureWhite,
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append(stringResource(R.string.login_terms_link))
                        }
                        append(stringResource(R.string.login_footer_and))
                        withStyle(
                            SpanStyle(
                                color = PureWhite,
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append(stringResource(R.string.login_privacy_link))
                        }
                        append(stringResource(R.string.login_footer_period))
                    }

                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable(
                                role = Role.Button,
                                onClick = onOpenTerms
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .graphicsLayer { alpha = footerAlpha.value }
                            .testTag("terms_footer_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = footerText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
