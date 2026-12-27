package com.example.data.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/** Recursively unwraps ContextWrapper layers (e.g. Compose ContextThemeWrapper) to reach the host Activity. */
tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

class StudyMateAuthRepository(
    context: Context,
    private val firebaseAuth: FirebaseAuth = Firebase.auth
) {
    private val appContext = context.applicationContext
    private val credentialManager: CredentialManager = CredentialManager.create(appContext)

    val currentUser: AuthUser?
        get() = firebaseAuth.currentUser?.toAuthUser()

    fun authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    private fun resolveWebClientId(): String? = runCatching {
        appContext.getString(R.string.default_web_client_id).takeIf { it.isNotBlank() }
    }.getOrNull()

    private fun isNetworkAvailable(): Boolean {
        val manager = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return true
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /**
     * Silent auto sign-in check on startup using GetGoogleIdOption in its own single-option request.
     * Never surfaces interactive errors; returns null if no previously authorized account is ready.
     */
    suspend fun attemptSilentSignIn(activity: Activity): AuthUser? {
        firebaseAuth.currentUser?.let { return it.toAuthUser() }
        if (!isNetworkAvailable()) return null
        val clientId = resolveWebClientId() ?: return null

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val credential = credentialManager.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authResult = firebaseAuth
                    .signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
                    .await()
                authResult.user?.toAuthUser()
            } else {
                null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(TAG, "Silent Google Sign-In unavailable: ${e.javaClass.simpleName}")
            null
        }
    }

    /**
     * Interactive Google Sign-In using GetSignInWithGoogleOption exclusively (one option per request).
     * Authenticates with Firebase Authentication via the Google ID token.
     */
    suspend fun signInWithGoogleInteractive(
        activity: Activity,
        onPhaseChange: (SignInPhase) -> Unit
    ): GoogleSignInOutcome {
        if (!isNetworkAvailable()) {
            return GoogleSignInOutcome.Failure(
                AuthNotice(
                    kind = AuthNoticeKind.NETWORK_ERROR,
                    titleRes = R.string.error_network_title,
                    messageRes = R.string.error_network_message
                )
            )
        }

        val clientId = resolveWebClientId() ?: return GoogleSignInOutcome.Failure(
            AuthNotice(
                kind = AuthNoticeKind.CONFIGURATION_ERROR,
                titleRes = R.string.error_config_title,
                messageRes = R.string.error_config_message,
                detail = "Missing default_web_client_id generated from google-services.json"
            )
        )

        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        return try {
            onPhaseChange(SignInPhase.SELECTING_ACCOUNT)
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential

            if (credential !is CustomCredential || credential.type != TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                return GoogleSignInOutcome.Failure(
                    AuthNotice(
                        kind = AuthNoticeKind.INVALID_CREDENTIALS,
                        titleRes = R.string.error_invalid_credentials_title,
                        messageRes = R.string.error_invalid_credentials_message,
                        detail = "Unexpected credential type returned by Google."
                    )
                )
            }

            val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
            onPhaseChange(SignInPhase.VERIFYING_WITH_FIREBASE)

            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
            val authResult = firebaseAuth.signInWithCredential(firebaseCredential).await()
            val user = authResult.user?.toAuthUser()

            if (user != null) {
                GoogleSignInOutcome.Success(user)
            } else {
                GoogleSignInOutcome.Failure(
                    AuthNotice(
                        kind = AuthNoticeKind.FIREBASE_ERROR,
                        titleRes = R.string.error_generic_title,
                        messageRes = R.string.error_generic_message
                    )
                )
            }
        } catch (e: GetCredentialCancellationException) {
            // Log cancellation as a warning for SHA-1 / OAuth configuration observability.
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            GoogleSignInOutcome.Cancelled
        } catch (e: CancellationException) {
            // Re-throw coroutine cancellation so composition unmount is never reported as failure.
            throw e
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google credential available: ${e.message}", e)
            GoogleSignInOutcome.Failure(
                AuthNotice(
                    kind = AuthNoticeKind.NO_CREDENTIAL,
                    titleRes = R.string.error_no_credential_title,
                    messageRes = R.string.error_no_credential_message,
                    detail = e.localizedMessage
                )
            )
        } catch (e: GoogleIdTokenParsingException) {
            Log.e(TAG, "Invalid Google ID token", e)
            GoogleSignInOutcome.Failure(
                AuthNotice(
                    kind = AuthNoticeKind.INVALID_CREDENTIALS,
                    titleRes = R.string.error_invalid_credentials_title,
                    messageRes = R.string.error_invalid_credentials_message,
                    detail = e.localizedMessage
                )
            )
        } catch (e: FirebaseNetworkException) {
            Log.w(TAG, "Firebase network error", e)
            GoogleSignInOutcome.Failure(
                AuthNotice(
                    kind = AuthNoticeKind.NETWORK_ERROR,
                    titleRes = R.string.error_network_title,
                    messageRes = R.string.error_network_message
                )
            )
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Log.e(TAG, "Invalid Firebase credentials: ${e.errorCode}", e)
            GoogleSignInOutcome.Failure(
                AuthNotice(
                    kind = AuthNoticeKind.INVALID_CREDENTIALS,
                    titleRes = R.string.error_invalid_credentials_title,
                    messageRes = R.string.error_invalid_credentials_message,
                    detail = e.errorCode
                )
            )
        } catch (e: FirebaseAuthException) {
            Log.e(TAG, "Firebase authentication error: ${e.errorCode}", e)
            val isNetwork = e.errorCode == "ERROR_NETWORK_REQUEST_FAILED"
            GoogleSignInOutcome.Failure(
                AuthNotice(
                    kind = if (isNetwork) AuthNoticeKind.NETWORK_ERROR else AuthNoticeKind.FIREBASE_ERROR,
                    titleRes = if (isNetwork) R.string.error_network_title else R.string.error_generic_title,
                    messageRes = if (isNetwork) R.string.error_network_message else R.string.error_generic_message,
                    detail = if (isNetwork) null else "${e.errorCode}: ${e.localizedMessage.orEmpty()}".trim()
                )
            )
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Credential Manager error: ${e.type}", e)
            GoogleSignInOutcome.Failure(
                AuthNotice(
                    kind = AuthNoticeKind.FIREBASE_ERROR,
                    titleRes = R.string.error_generic_title,
                    messageRes = R.string.error_generic_message,
                    detail = e.localizedMessage ?: e.type
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected Google Sign-In failure", e)
            GoogleSignInOutcome.Failure(
                AuthNotice(
                    kind = AuthNoticeKind.FIREBASE_ERROR,
                    titleRes = R.string.error_generic_title,
                    messageRes = R.string.error_generic_message,
                    detail = e.localizedMessage
                )
            )
        }
    }

    /** Clears Credential Manager state and signs out from Firebase inside NonCancellable. */
    suspend fun signOut() {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                firebaseAuth.signOut()
            }
        }
    }

    private companion object {
        const val TAG = "Auth"
    }
}
