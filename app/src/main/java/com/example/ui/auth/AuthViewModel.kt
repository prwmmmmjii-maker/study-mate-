package com.example.ui.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.auth.AuthNotice
import com.example.data.auth.AuthNoticeKind
import com.example.data.auth.AuthPreferences
import com.example.data.auth.AuthScreenState
import com.example.data.auth.AuthUiState
import com.example.data.auth.GoogleSignInOutcome
import com.example.data.auth.SignInPhase
import com.example.data.auth.StudyMateAuthRepository
import com.example.data.auth.toAuthUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: StudyMateAuthRepository,
    private val authPreferences: AuthPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var hasInitialized = false
    private var isSignInInFlight = false
    private var isSignOutInFlight = false

    init {
        observeAuthState()
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            authRepository.authStateFlow().collect { firebaseUser ->
                val currentScreen = _uiState.value.screen
                if (firebaseUser == null) {
                    // Only force back to Login if we were previously in an authenticated state.
                    if (currentScreen is AuthScreenState.Welcome ||
                        currentScreen is AuthScreenState.StageTwoPlaceholder
                    ) {
                        _uiState.update {
                            it.copy(
                                screen = AuthScreenState.Login(
                                    notice = if (isSignOutInFlight) {
                                        AuthNotice(
                                            kind = AuthNoticeKind.SIGNED_OUT,
                                            titleRes = R.string.signed_out_title,
                                            messageRes = R.string.signed_out_message,
                                            canRetry = false
                                        )
                                    } else {
                                        null
                                    }
                                ),
                                isSigningOut = false
                            )
                        }
                    }
                } else if (currentScreen is AuthScreenState.Welcome) {
                    _uiState.update {
                        it.copy(screen = currentScreen.copy(user = firebaseUser.toAuthUser()))
                    }
                } else if (currentScreen is AuthScreenState.StageTwoPlaceholder) {
                    _uiState.update {
                        it.copy(screen = currentScreen.copy(user = firebaseUser.toAuthUser()))
                    }
                }
            }
        }
    }

    /** Called once from the root Composable with a resolved Activity reference. */
    fun initialize(activity: Activity?) {
        if (hasInitialized) return
        hasInitialized = true

        viewModelScope.launch {
            val existingUser = authRepository.currentUser
            if (existingUser != null) {
                authPreferences.markIntroSeen()
                _uiState.update {
                    it.copy(
                        screen = AuthScreenState.Welcome(
                            user = existingUser,
                            isReturningUser = true
                        )
                    )
                }
                return@launch
            }

            val seenIntro = authPreferences.hasSeenIntro()
            if (!seenIntro) {
                _uiState.update { it.copy(screen = AuthScreenState.CinematicIntro) }
                return@launch
            }

            val silentUser = if (activity != null) {
                authRepository.attemptSilentSignIn(activity)
            } else {
                null
            }

            if (silentUser != null) {
                _uiState.update {
                    it.copy(
                        screen = AuthScreenState.Welcome(
                            user = silentUser,
                            isReturningUser = true
                        )
                    )
                }
            } else {
                _uiState.update { it.copy(screen = AuthScreenState.Login()) }
            }
        }
    }

    fun onIntroCompleted() {
        if (_uiState.value.screen !is AuthScreenState.CinematicIntro) return
        viewModelScope.launch {
            authPreferences.markIntroSeen()
            _uiState.update { it.copy(screen = AuthScreenState.Login()) }
        }
    }

    fun onGoogleSignInClicked(activity: Activity?) {
        if (isSignInInFlight || isSignOutInFlight) return

        if (activity == null) {
            _uiState.update {
                it.copy(
                    screen = AuthScreenState.Login(
                        notice = AuthNotice(
                            kind = AuthNoticeKind.FIREBASE_ERROR,
                            titleRes = R.string.error_generic_title,
                            messageRes = R.string.error_no_activity
                        )
                    )
                )
            }
            return
        }

        isSignInInFlight = true
        _uiState.update {
            it.copy(screen = AuthScreenState.SigningIn(SignInPhase.SELECTING_ACCOUNT))
        }

        viewModelScope.launch {
            try {
                val outcome = authRepository.signInWithGoogleInteractive(
                    activity = activity,
                    onPhaseChange = { phase ->
                        _uiState.update {
                            it.copy(screen = AuthScreenState.SigningIn(phase))
                        }
                    }
                )

                when (outcome) {
                    is GoogleSignInOutcome.Success -> {
                        _uiState.update {
                            it.copy(
                                screen = AuthScreenState.Welcome(
                                    user = outcome.user,
                                    isReturningUser = false
                                )
                            )
                        }
                    }

                    GoogleSignInOutcome.Cancelled -> {
                        _uiState.update {
                            it.copy(
                                screen = AuthScreenState.Login(
                                    notice = AuthNotice(
                                        kind = AuthNoticeKind.CANCELLED,
                                        titleRes = R.string.error_cancelled_title,
                                        messageRes = R.string.error_cancelled_message,
                                        canRetry = true
                                    )
                                )
                            )
                        }
                    }

                    is GoogleSignInOutcome.Failure -> {
                        _uiState.update {
                            it.copy(screen = AuthScreenState.Login(notice = outcome.notice))
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                isSignInInFlight = false
            }
        }
    }

    fun onDismissNotice() {
        val current = _uiState.value.screen
        if (current is AuthScreenState.Login && current.notice != null) {
            _uiState.update { it.copy(screen = AuthScreenState.Login(notice = null)) }
        }
    }

    fun onContinueFromWelcome() {
        val current = _uiState.value.screen
        if (current is AuthScreenState.Welcome) {
            _uiState.update {
                it.copy(screen = AuthScreenState.StageTwoPlaceholder(current.user))
            }
        }
    }

    fun onBackToWelcome() {
        val current = _uiState.value.screen
        if (current is AuthScreenState.StageTwoPlaceholder) {
            _uiState.update {
                it.copy(screen = AuthScreenState.Welcome(current.user, isReturningUser = false))
            }
        }
    }

    fun onSignOutClicked() {
        if (isSignOutInFlight) return
        isSignOutInFlight = true
        _uiState.update { it.copy(isSigningOut = true) }

        viewModelScope.launch {
            try {
                authRepository.signOut()
                _uiState.update {
                    it.copy(
                        screen = AuthScreenState.Login(
                            notice = AuthNotice(
                                kind = AuthNoticeKind.SIGNED_OUT,
                                titleRes = R.string.signed_out_title,
                                messageRes = R.string.signed_out_message,
                                canRetry = false
                            )
                        ),
                        isSigningOut = false
                    )
                }
            } finally {
                isSignOutInFlight = false
            }
        }
    }

    fun setTermsSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showTermsSheet = visible) }
    }
}
