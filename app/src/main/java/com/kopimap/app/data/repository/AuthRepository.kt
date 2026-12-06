package com.kopimap.app.data.repository

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.kopimap.app.data.local.SessionManager
import com.kopimap.app.data.local.UserDao
import com.kopimap.app.data.local.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest

data class AuthUser(
    val uid: String,
    val name: String,
    val email: String,
    val isCloudAuth: Boolean
)

class AuthRepository(
    private val context: Context,
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) {
    fun isFirebaseEnabled(): Boolean {
        return try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    fun getCurrentUser(): AuthUser? {
        if (isFirebaseEnabled()) {
            val fbUser = FirebaseAuth.getInstance().currentUser
            if (fbUser != null) {
                val name = fbUser.displayName?.ifBlank { sessionManager.getName() }
                    ?: sessionManager.getName().ifBlank { fbUser.email?.substringBefore("@").orEmpty() }
                return AuthUser(
                    uid = fbUser.uid,
                    name = name,
                    email = fbUser.email.orEmpty(),
                    isCloudAuth = true
                )
            }
        }
        return if (sessionManager.isLoggedIn()) {
            AuthUser(
                uid = sessionManager.getUid(),
                name = sessionManager.getName(),
                email = sessionManager.getEmail(),
                isCloudAuth = false
            )
        } else {
            null
        }
    }

    suspend fun login(email: String, password: String): Result<AuthUser> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()
        if (isFirebaseEnabled()) {
            try {
                val auth = FirebaseAuth.getInstance()
                val result = auth.signInWithEmailAndPassword(cleanEmail, password).await()
                val user = result.user
                    ?: return@withContext Result.failure(Exception("Gagal memuat data pengguna."))
                val displayName = user.displayName?.ifBlank { cleanEmail.substringBefore("@") }
                    ?: cleanEmail.substringBefore("@")
                sessionManager.saveSession(user.uid, displayName, user.email ?: cleanEmail)
                Result.success(AuthUser(user.uid, displayName, user.email ?: cleanEmail, true))
            } catch (e: Exception) {
                Result.failure(Exception(mapAuthError(e)))
            }
        } else {
            try {
                val existing = userDao.findByEmail(cleanEmail)
                    ?: return@withContext Result.failure(
                        Exception("Email belum terdaftar. Silakan daftar akun terlebih dahulu.")
                    )
                if (existing.passwordHash != hashPassword(password)) {
                    return@withContext Result.failure(
                        Exception("Password salah. Periksa kembali password Anda.")
                    )
                }
                sessionManager.saveSession(existing.uid, existing.name, existing.email)
                Result.success(AuthUser(existing.uid, existing.name, existing.email, false))
            } catch (e: Exception) {
                Result.failure(Exception("Gagal login: ${e.localizedMessage ?: "Terjadi kesalahan."}"))
            }
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<AuthUser> =
        withContext(Dispatchers.IO) {
            val cleanName = name.trim()
            val cleanEmail = email.trim().lowercase()
            if (isFirebaseEnabled()) {
                try {
                    val auth = FirebaseAuth.getInstance()
                    val result = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
                    val user = result.user
                        ?: return@withContext Result.failure(Exception("Registrasi gagal."))
                    val profileUpdate = UserProfileChangeRequest.Builder()
                        .setDisplayName(cleanName)
                        .build()
                    user.updateProfile(profileUpdate).await()
                    sessionManager.saveSession(user.uid, cleanName, user.email ?: cleanEmail)
                    Result.success(AuthUser(user.uid, cleanName, user.email ?: cleanEmail, true))
                } catch (e: Exception) {
                    Result.failure(Exception(mapAuthError(e)))
                }
            } else {
                try {
                    val existing = userDao.findByEmail(cleanEmail)
                    if (existing != null) {
                        return@withContext Result.failure(
                            Exception("Email sudah terdaftar. Silakan gunakan email lain atau login.")
                        )
                    }
                    val newUser = UserEntity(
                        name = cleanName,
                        email = cleanEmail,
                        passwordHash = hashPassword(password)
                    )
                    userDao.insert(newUser)
                    sessionManager.saveSession(newUser.uid, newUser.name, newUser.email)
                    Result.success(AuthUser(newUser.uid, newUser.name, newUser.email, false))
                } catch (e: Exception) {
                    Result.failure(Exception("Gagal mendaftar: ${e.localizedMessage ?: "Terjadi kesalahan."}"))
                }
            }
        }

    fun logout() {
        if (isFirebaseEnabled()) {
            try {
                FirebaseAuth.getInstance().signOut()
            } catch (_: Exception) {
            }
        }
        sessionManager.clearSession()
    }

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun mapAuthError(e: Exception): String {
        val msg = e.localizedMessage.orEmpty().lowercase()
        return when {
            "network" in msg -> "Tidak ada koneksi internet. Periksa jaringan Anda."
            "already in use" in msg -> "Email sudah terdaftar. Silakan login."
            "badly formatted" in msg -> "Format email tidak valid."
            "invalid" in msg || "wrong" in msg || "credential" in msg ->
                "Email atau password salah."
            "weak" in msg || "at least 6" in msg -> "Password minimal 6 karakter."
            else -> e.localizedMessage ?: "Autentikasi gagal. Coba lagi."
        }
    }
}
