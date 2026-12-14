package com.gavin.dapurwawa.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

/** Status login aplikasi. */
sealed interface Session {
    data object SignedOut : Session
    data object Guest : Session
    data class User(val id: String, val name: String, val email: String) : Session
}

@Serializable
private data class LocalUser(
    val id: String,
    val name: String,
    val email: String,
    val salt: String,
    val passwordHash: String,
)

/**
 * Login & register.
 *
 * Untuk sekarang akun disimpan di HP (SharedPreferences) karena API belum dibuat.
 * Password tidak disimpan apa adanya, tapi di-hash (SHA-256 + salt).
 * Nanti cukup ganti isi [login] dan [register] dengan panggilan ke API.
 */
class AuthRepository(
    private val prefs: SharedPreferences,
    private val accountRepository: AccountRepository,
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val _session = MutableStateFlow(loadSession())
    val session: StateFlow<Session> = _session.asStateFlow()

    init {
        accountRepository.switchUser((_session.value as? Session.User)?.id)
    }

    fun login(email: String, password: String): Result<Unit> {
        val user = users().find { it.email.equals(email.trim(), ignoreCase = true) }
        if (user == null || hash(password, user.salt) != user.passwordHash) {
            return Result.failure(IllegalArgumentException("Wrong email or password."))
        }
        startSession(user)
        return Result.success(Unit)
    }

    fun register(name: String, email: String, password: String): Result<Unit> {
        val cleanEmail = email.trim()
        validateRegister(name, cleanEmail, password)?.let { return Result.failure(IllegalArgumentException(it)) }
        if (users().any { it.email.equals(cleanEmail, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("An account with this email already exists."))
        }
        val salt = newSalt()
        val user = LocalUser(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            email = cleanEmail,
            salt = salt,
            passwordHash = hash(password, salt),
        )
        saveUsers(users() + user)
        startSession(user)
        accountRepository.updateProfile(user.name, "") // bio dikosongkan, user isi sendiri
        return Result.success(Unit)
    }

    fun continueAsGuest() {
        prefs.edit { putString(KEY_SESSION, GUEST) }
        accountRepository.switchUser(null)
        _session.value = Session.Guest
    }

    fun signOut() {
        prefs.edit { remove(KEY_SESSION) }
        accountRepository.switchUser(null)
        _session.value = Session.SignedOut
    }

    private fun startSession(user: LocalUser) {
        prefs.edit { putString(KEY_SESSION, user.id) }
        accountRepository.switchUser(user.id)
        _session.value = Session.User(user.id, user.name, user.email)
    }

    private fun loadSession(): Session = when (val saved = prefs.getString(KEY_SESSION, null)) {
        null -> Session.SignedOut
        GUEST -> Session.Guest
        else -> users().find { it.id == saved }?.let { Session.User(it.id, it.name, it.email) } ?: Session.SignedOut
    }

    private fun users(): List<LocalUser> =
        prefs.getString(KEY_USERS, null)
            ?.let { runCatching { json.decodeFromString<List<LocalUser>>(it) }.getOrNull() }
            ?: emptyList()

    private fun saveUsers(users: List<LocalUser>) =
        prefs.edit { putString(KEY_USERS, json.encodeToString(users)) }

    private fun newSalt(): String {
        val bytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hash(password: String, salt: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest((salt + password).toByteArray())
            .joinToString("") { "%02x".format(it) }

    companion object {
        private const val KEY_USERS = "auth_users"
        private const val KEY_SESSION = "auth_session"
        private const val GUEST = "guest"

        /** Validasi form register. Mengembalikan pesan error, atau null kalau valid. */
        fun validateRegister(name: String, email: String, password: String): String? = when {
            name.isBlank() -> "Please enter your name."
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Please enter a valid email."
            password.length < 6 -> "Password must be at least 6 characters."
            else -> null
        }
    }
}
