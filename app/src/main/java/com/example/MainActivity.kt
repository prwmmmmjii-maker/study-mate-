package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.auth.AuthPreferences
import com.example.data.auth.AuthScreenState
import com.example.data.auth.StudyMateAuthRepository
import com.example.data.auth.findActivity
import com.example.ui.auth.AuthViewModel
import com.example.ui.components.TermsBottomSheet
import com.example.ui.screens.CinematicIntroScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.StageTwoPlaceholderScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.PureBlack
import com.example.ui.theme.StudyMateTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            StudyMateTheme {
                StudyMateAuthRoot()
            }
        }
    }
}

@Composable
private fun StudyMateAuthRoot() {
    val context = LocalContext.current
    val activity = context.findActivity()

    val viewModel: AuthViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                AuthViewModel(
                    authRepository = StudyMateAuthRepository(app),
                    authPreferences = AuthPreferences(app)
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(activity) {
        viewModel.initialize(activity)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        AnimatedContent(
            targetState = uiState.screen,
            contentKey = { state ->
                when (state) {
                    is AuthScreenState.Initializing -> "initializing"
                    is AuthScreenState.CinematicIntro -> "intro"
                    is AuthScreenState.Login,
                    is AuthScreenState.SigningIn -> "login"
                    is AuthScreenState.Welcome -> "welcome_${state.user.uid}"
                    is AuthScreenState.StageTwoPlaceholder -> "stage2_${state.user.uid}"
                }
            },
            transitionSpec = {
                val enter = fadeIn(
                    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
                ) + slideInVertically(
                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                    initialOffsetY = { fullHeight -> (fullHeight * 0.035f).toInt() }
                )
                val exit = fadeOut(
                    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                ) + slideOutVertically(
                    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                    targetOffsetY = { fullHeight -> -(fullHeight * 0.02f).toInt() }
                )
                enter togetherWith exit
            },
            label = "studymate_auth_transition"
        ) { screen ->
            when (screen) {
                is AuthScreenState.Initializing -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PureBlack)
                    )
                }

                is AuthScreenState.CinematicIntro -> {
                    CinematicIntroScreen(
                        onIntroComplete = viewModel::onIntroCompleted
                    )
                }

                is AuthScreenState.Login -> {
                    LoginScreen(
                        notice = screen.notice,
                        isSigningIn = false,
                        signInPhase = null,
                        onGoogleSignInClick = { viewModel.onGoogleSignInClicked(activity) },
                        onDismissNotice = viewModel::onDismissNotice,
                        onOpenTerms = { viewModel.setTermsSheetVisible(true) }
                    )
                }

                is AuthScreenState.SigningIn -> {
                    LoginScreen(
                        notice = null,
                        isSigningIn = true,
                        signInPhase = screen.phase,
                        onGoogleSignInClick = { viewModel.onGoogleSignInClicked(activity) },
                        onDismissNotice = viewModel::onDismissNotice,
                        onOpenTerms = { viewModel.setTermsSheetVisible(true) }
                    )
                }

                is AuthScreenState.Welcome -> {
                    WelcomeScreen(
                        user = screen.user,
                        isReturningUser = screen.isReturningUser,
                        isSigningOut = uiState.isSigningOut,
                        onContinueClick = viewModel::onContinueFromWelcome,
                        onSignOutClick = viewModel::onSignOutClicked
                    )
                }

                is AuthScreenState.StageTwoPlaceholder -> {
                    StageTwoPlaceholderScreen(
                        user = screen.user,
                        isSigningOut = uiState.isSigningOut,
                        onBackClick = viewModel::onBackToWelcome,
                        onSignOutClick = viewModel::onSignOutClicked
                    )
                }
            }
        }

        if (uiState.showTermsSheet) {
            TermsBottomSheet(
                onDismiss = { viewModel.setTermsSheetVisible(false) }
            )
        }
    }
}
