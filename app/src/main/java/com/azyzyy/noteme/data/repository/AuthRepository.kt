package com.azyzyy.noteme.data.repository

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser? get() = auth.currentUser

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> = runCatching {
        auth.signInWithEmailAndPassword(email, password).await().user!!
    }

    suspend fun registerWithEmail(email: String, password: String): Result<FirebaseUser> = runCatching {
        auth.createUserWithEmailAndPassword(email, password).await().user!!
    }

    suspend fun signInWithGoogle(context: Context, webClientId: String): FirebaseUser {
        val credentialManager = CredentialManager.create(context)

        // Fast path: jika akun sudah pernah authorize app ini, langsung auto-select tanpa buka picker UI.
        // Kalau gagal (belum pernah login / belum ada akun authorized) → fall through ke slow path.
        val credential = try {
            val fastOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(true)
                .build()
            credentialManager.getCredential(
                context,
                GetCredentialRequest.Builder().addCredentialOption(fastOption).build()
            ).credential
        } catch (e: CancellationException) {
            throw e  // wajib re-throw agar cooperative cancellation coroutine tetap berfungsi
        } catch (e: GetCredentialCancellationException) {
            throw e  // user dismiss → biarkan ViewModel handle sebagai Idle
        } catch (_: Exception) {
            // Slow path: tidak ada akun yang sudah authorized → tampilkan account picker lengkap
            val fullOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            credentialManager.getCredential(
                context,
                GetCredentialRequest.Builder().addCredentialOption(fullOption).build()
            ).credential
        }

        check(
            credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) { "Invalid credential type: ${credential.type}" }
        val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
        return auth.signInWithCredential(authCredential).await().user!!
    }

    fun signOut() = auth.signOut()
}
