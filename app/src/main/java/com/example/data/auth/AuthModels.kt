package com.example.data.auth

import androidx.annotation.StringRes
import com.google.firebase.auth.FirebaseUser

data class AuthUser(
    val uid: String,
    val displayName: String,
    val firstName: String,
    val email: String,
    val photoUrl: String?
)

fun FirebaseUser.toAuthUser(): AuthUser {
    val resolvedName = displayName?.trim().takeUnless { it.isNullOrBlank() }
        ?: email?.substringBefore('@')?.replaceFirstChar { it.uppercase() }
        ?: "Student"
    val resolvedFirst = resolvedName.substringBefore(' ').ifBlank { resolvedName }
    return AuthUser(
        uid = uid,
        displayName = resolvedName,
        firstName = resolvedFirst,
        email = email.orEmpty(),
        photoUrl = photoUrl?.toString()
    )
}

enum class AuthNoticeKind {
    CANCELLED,
    NETWORK_ERROR,
    CONFIGURATION_ERROR,
    INVALID_CREDENTIALS,
    NO_CREDENTIAL,
    FIREBASE_ERROR,
    SIGNED_OUT
}

data class AuthNotice(
    val kind: AuthNoticeKind,
    @StringRes val titleRes: Int,
    @StringRes val messageRes: Int,
    val detail: String? = null,
    val canRetry: Boolean = true
)

enum class SignInPhase {
    SELECTING_ACCOUNT,
    VERIFYING_WITH_FIREBASE
}

sealed interface AuthScreenState {
    /** Cold start while checking active session and first-open intro state. */
    data object Initializing : AuthScreenState

    /** First app opening cinematic sequence. */
    data object CinematicIntro : AuthScreenState

    /** Unauthenticated login state (optionally presenting cancellation, error, or signed-out notice). */
    data class Login(
        val notice: AuthNotice? = null
    ) : AuthScreenState

    /** Interactive Google Sign-In flow in progress. */
    data class SigningIn(
        val phase: SignInPhase
    ) : AuthScreenState

    /** Post-login welcome state displaying Google profile details. */
    data class Welcome(
        val user: AuthUser,
        val isReturningUser: Boolean = false
    ) : AuthScreenState

    /** Stage 2 placeholder reached after tapping Continue on Welcome. */
    data class StageTwoPlaceholder(
        val user: AuthUser
    ) : AuthScreenState
}

data class AuthUiState(
    val screen: AuthScreenState = AuthScreenState.Initializing,
    val isSigningOut: Boolean = false,
    val showTermsSheet: Boolean = false
)

sealed interface GoogleSignInOutcome {
    data class Success(val user: AuthUser) : GoogleSignInOutcome
    data object Cancelled : GoogleSignInOutcome
    data class Failure(val notice: AuthNotice) : GoogleSignInOutcome
}
