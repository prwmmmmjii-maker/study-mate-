package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.auth.AuthUser
import com.example.ui.components.MonochromeBackdrop
import com.example.ui.theme.BorderMedium
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Post-authentication personalized welcome screen displaying the user's real Google profile photo,
 * display name, and email address with a smooth profile reveal animation.
 */
@Composable
fun WelcomeScreen(
    user: AuthUser,
    isReturningUser: Boolean,
    isSigningOut: Boolean,
    onContinueClick: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val avatarScale = remember { Animatable(0.82f) }
    val avatarAlpha = remember { Animatable(0f) }
    val ringExpand = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(22f) }
    val cardAlpha = remember { Animatable(0f) }
    val cardOffsetY = remember { Animatable(24f) }
    val ctaAlpha = remember { Animatable(0f) }

    LaunchedEffect(user.uid) {
        launch {
            avatarAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
        launch {
            avatarScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            ringExpand.animateTo(1f, tween(980, easing = FastOutSlowInEasing))
        }
        launch {
            delay(180L)
            textAlpha.animateTo(1f, tween(540, easing = FastOutSlowInEasing))
        }
        launch {
            delay(180L)
            textOffsetY.animateTo(0f, tween(600, easing = FastOutSlowInEasing))
        }
        launch {
            delay(300L)
            cardAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
        launch {
            delay(300L)
            cardOffsetY.animateTo(0f, tween(560, easing = FastOutSlowInEasing))
        }
        launch {
            delay(420L)
            ctaAlpha.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
            .testTag("welcome_screen"),
        contentAlignment = Alignment.Center
    ) {
        MonochromeBackdrop(
            intensity = 0.85f,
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .graphicsLayer { alpha = textAlpha.value }
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(PureWhite)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.welcome_eyebrow),
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryText
                    )
                }

                // Centered profile photo, greeting, and Google account card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(148.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val expand = ringExpand.value
                            val baseRadius = size.minDimension * 0.33f
                            drawCircle(
                                color = PureWhite.copy(alpha = 0.14f * expand),
                                radius = baseRadius + 16.dp.toPx() * expand,
                                style = Stroke(width = 1.dp.toPx())
                            )
                            drawCircle(
                                color = PureWhite.copy(alpha = 0.06f * expand),
                                radius = baseRadius + 30.dp.toPx() * expand,
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = CardSurface,
                            border = BorderStroke(1.5.dp, BorderMedium),
                            modifier = Modifier
                                .size(96.dp)
                                .graphicsLayer {
                                    alpha = avatarAlpha.value
                                    scaleX = avatarScale.value
                                    scaleY = avatarScale.value
                                }
                        ) {
                            if (!user.photoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = user.photoUrl,
                                    contentDescription = stringResource(
                                        R.string.welcome_profile_photo_desc,
                                        user.displayName
                                    ),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = user.firstName.firstOrNull()?.uppercase() ?: "S",
                                        style = MaterialTheme.typography.displayMedium,
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = stringResource(R.string.welcome_greeting, user.firstName),
                        style = MaterialTheme.typography.displayLarge,
                        color = PureWhite,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.graphicsLayer {
                            alpha = textAlpha.value
                            translationY = textOffsetY.value * density
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isReturningUser) {
                            stringResource(R.string.welcome_returning_subtitle)
                        } else {
                            stringResource(R.string.welcome_subtitle)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = SecondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.graphicsLayer {
                            alpha = textAlpha.value
                            translationY = textOffsetY.value * density
                        }
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Minimal identity summary card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = cardAlpha.value
                                translationY = cardOffsetY.value * density
                            }
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.welcome_account_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedText
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.VerifiedUser,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = stringResource(R.string.welcome_verified_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = user.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (user.email.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = user.email,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SecondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .padding(bottom = 8.dp)
                        .graphicsLayer { alpha = ctaAlpha.value }
                ) {
                    Surface(
                        onClick = onContinueClick,
                        enabled = !isSigningOut,
                        shape = RoundedCornerShape(16.dp),
                        color = PureWhite,
                        contentColor = PureBlack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("welcome_continue_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.action_continue),
                                style = MaterialTheme.typography.labelLarge,
                                color = PureBlack
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = PureBlack,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        onClick = onSignOutClick,
                        enabled = !isSigningOut,
                        shape = RoundedCornerShape(16.dp),
                        color = PureBlack,
                        contentColor = PureWhite,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("welcome_sign_out_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (isSigningOut) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = PureWhite,
                                    trackColor = BorderSubtle,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.action_signing_out),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SecondaryText
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                                    contentDescription = null,
                                    tint = SecondaryText,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.action_sign_out),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
