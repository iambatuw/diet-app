package com.sofraplan.app.data.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sofraplan.app.data.model.UserAccount
import com.sofraplan.app.data.model.UserPreferences
import com.sofraplan.app.data.model.WeeklyMealPlan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

private val Context.sofraDataStore: DataStore<Preferences> by preferencesDataStore(name = "sofraplan_prefs")

sealed interface AuthResult {
    data class Success(val account: UserAccount) : AuthResult
    data class Error(val message: String) : AuthResult
}

data class SessionSnapshot(
    val activeAccount: UserAccount?,
    val preferences: UserPreferences,
    val currentPlan: WeeklyMealPlan?
)

class AuthAndPreferencesStore(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val ACCOUNTS_JSON = stringPreferencesKey("accounts_json")
        val ACTIVE_EMAIL = stringPreferencesKey("active_email")
        val PREFS_BY_EMAIL_JSON = stringPreferencesKey("prefs_by_email_json")
        val PLANS_BY_EMAIL_JSON = stringPreferencesKey("plans_by_email_json")
    }

    val sessionFlow: Flow<SessionSnapshot> = context.sofraDataStore.data.map { prefs ->
        val activeEmail = prefs[Keys.ACTIVE_EMAIL]
        val accounts = decodeAccounts(prefs[Keys.ACCOUNTS_JSON])
        val activeAccount = when (activeEmail) {
            null -> null
            GUEST_EMAIL -> UserAccount(
                email = GUEST_EMAIL,
                passwordHash = "",
                salt = "",
                isGuest = true
            )
            else -> accounts[activeEmail]
        }

        val prefsMap = decodePrefsMap(prefs[Keys.PREFS_BY_EMAIL_JSON])
        val plansMap = decodePlansMap(prefs[Keys.PLANS_BY_EMAIL_JSON])
        val userPrefs = activeEmail?.let { prefsMap[it] } ?: UserPreferences()
        val userPlan = activeEmail?.let { plansMap[it] }

        SessionSnapshot(
            activeAccount = activeAccount,
            preferences = userPrefs,
            currentPlan = userPlan
        )
    }

    suspend fun register(emailRaw: String, password: String): AuthResult {
        val email = emailRaw.trim().lowercase()
        if (!isValidEmail(email)) {
            return AuthResult.Error("Lütfen geçerli bir e-posta adresi girin.")
        }
        if (password.length < 6) {
            return AuthResult.Error("Şifreniz en az 6 karakter olmalıdır.")
        }

        val snapshot = context.sofraDataStore.data.first()
        val accounts = decodeAccounts(snapshot[Keys.ACCOUNTS_JSON]).toMutableMap()
        if (accounts.containsKey(email)) {
            return AuthResult.Error("Bu e-posta adresi zaten kayıtlı. Giriş yapmayı deneyin.")
        }

        val salt = generateSalt()
        val hash = hashPassword(password, salt)
        val account = UserAccount(email = email, passwordHash = hash, salt = salt, isGuest = false)
        accounts[email] = account

        context.sofraDataStore.edit { editPrefs ->
            editPrefs[Keys.ACCOUNTS_JSON] = json.encodeToString(accounts)
            editPrefs[Keys.ACTIVE_EMAIL] = email
        }
        return AuthResult.Success(account)
    }

    suspend fun login(emailRaw: String, password: String): AuthResult {
        val email = emailRaw.trim().lowercase()
        if (!isValidEmail(email)) {
            return AuthResult.Error("Lütfen geçerli bir e-posta adresi girin.")
        }
        if (password.isEmpty()) {
            return AuthResult.Error("Lütfen şifrenizi girin.")
        }

        val snapshot = context.sofraDataStore.data.first()
        val accounts = decodeAccounts(snapshot[Keys.ACCOUNTS_JSON])
        val existing = accounts[email]
            ?: return AuthResult.Error("Bu e-posta ile kayıtlı bir hesap bulunamadı.")

        val candidateHash = hashPassword(password, existing.salt)
        if (candidateHash != existing.passwordHash) {
            return AuthResult.Error("Şifre hatalı. Lütfen tekrar deneyin.")
        }

        context.sofraDataStore.edit { editPrefs ->
            editPrefs[Keys.ACTIVE_EMAIL] = email
        }
        return AuthResult.Success(existing)
    }

    suspend fun continueAsGuest(): UserAccount {
        val guest = UserAccount(email = GUEST_EMAIL, passwordHash = "", salt = "", isGuest = true)
        context.sofraDataStore.edit { editPrefs ->
            editPrefs[Keys.ACTIVE_EMAIL] = GUEST_EMAIL
        }
        return guest
    }

    suspend fun logout() {
        context.sofraDataStore.edit { editPrefs ->
            editPrefs.remove(Keys.ACTIVE_EMAIL)
        }
    }

    suspend fun savePreferences(preferences: UserPreferences) {
        context.sofraDataStore.edit { editPrefs ->
            val activeEmail = editPrefs[Keys.ACTIVE_EMAIL] ?: GUEST_EMAIL
            val map = decodePrefsMap(editPrefs[Keys.PREFS_BY_EMAIL_JSON]).toMutableMap()
            map[activeEmail] = preferences
            editPrefs[Keys.PREFS_BY_EMAIL_JSON] = json.encodeToString(map)
        }
    }

    suspend fun saveWeeklyPlan(plan: WeeklyMealPlan) {
        context.sofraDataStore.edit { editPrefs ->
            val activeEmail = editPrefs[Keys.ACTIVE_EMAIL] ?: GUEST_EMAIL
            val map = decodePlansMap(editPrefs[Keys.PLANS_BY_EMAIL_JSON]).toMutableMap()
            map[activeEmail] = plan
            editPrefs[Keys.PLANS_BY_EMAIL_JSON] = json.encodeToString(map)
        }
    }

    private fun decodeAccounts(raw: String?): Map<String, UserAccount> =
        runCatching {
            if (raw.isNullOrBlank()) emptyMap() else json.decodeFromString<Map<String, UserAccount>>(raw)
        }.getOrDefault(emptyMap())

    private fun decodePrefsMap(raw: String?): Map<String, UserPreferences> =
        runCatching {
            if (raw.isNullOrBlank()) emptyMap() else json.decodeFromString<Map<String, UserPreferences>>(raw)
        }.getOrDefault(emptyMap())

    private fun decodePlansMap(raw: String?): Map<String, WeeklyMealPlan> =
        runCatching {
            if (raw.isNullOrBlank()) emptyMap() else json.decodeFromString<Map<String, WeeklyMealPlan>>(raw)
        }.getOrDefault(emptyMap())

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt::$password".toByteArray(Charsets.UTF_8)
        val hashed = digest.digest(input)
        return hashed.joinToString("") { "%02x".format(it) }
    }

    private fun isValidEmail(email: String): Boolean {
        return email.contains("@") && email.contains(".") && email.length >= 5
    }

    companion object {
        const val GUEST_EMAIL = "misafir@sofraplan.app"
    }
}
