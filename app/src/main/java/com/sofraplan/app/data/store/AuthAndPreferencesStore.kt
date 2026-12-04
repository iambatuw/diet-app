package com.sofraplan.app.data.store

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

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
    private val writeMutex = Mutex()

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
        val userPrefs = activeEmail?.let { email ->
            (prefsMap[email] ?: UserPreferences()).copy(geminiApiKey = decryptGeminiKey(prefs[geminiKey(email)]))
        } ?: UserPreferences()
        val userPlan = activeEmail?.let { plansMap[it] }

        SessionSnapshot(
            activeAccount = activeAccount,
            preferences = userPrefs,
            currentPlan = userPlan
        )
    }

    suspend fun register(emailRaw: String, password: String): AuthResult = writeMutex.withLock {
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
            val prefsMap = decodePrefsMap(editPrefs[Keys.PREFS_BY_EMAIL_JSON]).toMutableMap()
            val current = prefsMap[email] ?: UserPreferences()
            if (current.plannerSeed == 0L) {
                prefsMap[email] = current.copy(plannerSeed = generatePlannerSeed())
                editPrefs[Keys.PREFS_BY_EMAIL_JSON] = json.encodeToString(prefsMap)
            }
        }
        return@withLock AuthResult.Success(account)
    }

    suspend fun login(emailRaw: String, password: String): AuthResult = writeMutex.withLock {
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

        val validPassword = if (existing.passwordHash.startsWith(PBKDF2_PREFIX)) {
            MessageDigest.isEqual(
                hashPassword(password, existing.salt).toByteArray(Charsets.UTF_8),
                existing.passwordHash.toByteArray(Charsets.UTF_8)
            )
        } else {
            MessageDigest.isEqual(
                hashLegacyPassword(password, existing.salt).toByteArray(Charsets.UTF_8),
                existing.passwordHash.toByteArray(Charsets.UTF_8)
            )
        }
        if (!validPassword) {
            return AuthResult.Error("Şifre hatalı. Lütfen tekrar deneyin.")
        }

        context.sofraDataStore.edit { editPrefs ->
            editPrefs[Keys.ACTIVE_EMAIL] = email
            if (!existing.passwordHash.startsWith(PBKDF2_PREFIX)) {
                val accounts = decodeAccounts(editPrefs[Keys.ACCOUNTS_JSON]).toMutableMap()
                accounts[email] = existing.copy(passwordHash = hashPassword(password, existing.salt))
                editPrefs[Keys.ACCOUNTS_JSON] = json.encodeToString(accounts)
            }
            val prefsMap = decodePrefsMap(editPrefs[Keys.PREFS_BY_EMAIL_JSON]).toMutableMap()
            val current = prefsMap[email] ?: UserPreferences()
            if (current.plannerSeed == 0L) {
                prefsMap[email] = current.copy(plannerSeed = generatePlannerSeed())
                editPrefs[Keys.PREFS_BY_EMAIL_JSON] = json.encodeToString(prefsMap)
            }
        }
        return@withLock AuthResult.Success(existing)
    }

    suspend fun continueAsGuest(): UserAccount = writeMutex.withLock {
        val guest = UserAccount(email = GUEST_EMAIL, passwordHash = "", salt = "", isGuest = true)
        context.sofraDataStore.edit { editPrefs ->
            editPrefs[Keys.ACTIVE_EMAIL] = GUEST_EMAIL
            val prefsMap = decodePrefsMap(editPrefs[Keys.PREFS_BY_EMAIL_JSON]).toMutableMap()
            val current = prefsMap[GUEST_EMAIL] ?: UserPreferences()
            if (current.plannerSeed == 0L || !current.onboardingCompleted) {
                prefsMap[GUEST_EMAIL] = current.copy(plannerSeed = generatePlannerSeed())
                editPrefs[Keys.PREFS_BY_EMAIL_JSON] = json.encodeToString(prefsMap)
            }
        }
        return@withLock guest
    }

    suspend fun logout() = writeMutex.withLock {
        context.sofraDataStore.edit { editPrefs ->
            editPrefs.remove(Keys.ACTIVE_EMAIL)
        }
    }

    suspend fun savePreferences(preferences: UserPreferences) = writeMutex.withLock {
        context.sofraDataStore.edit { editPrefs ->
            val activeEmail = editPrefs[Keys.ACTIVE_EMAIL] ?: GUEST_EMAIL
            val map = decodePrefsMap(editPrefs[Keys.PREFS_BY_EMAIL_JSON]).toMutableMap()
            map[activeEmail] = preferences.copy(geminiApiKey = "")
            editPrefs[Keys.PREFS_BY_EMAIL_JSON] = json.encodeToString(map)
            val key = geminiKey(activeEmail)
            if (preferences.geminiApiKey.isBlank()) {
                editPrefs.remove(key)
            } else {
                editPrefs[key] = encryptGeminiKey(preferences.geminiApiKey)
            }
        }
    }

    suspend fun saveWeeklyPlan(plan: WeeklyMealPlan) = writeMutex.withLock {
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

    private fun generatePlannerSeed(): Long {
        val v = SecureRandom().nextLong()
        return if (v == 0L) 1L else v
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    private fun hashPassword(password: String, salt: String): String {
        val spec = PBEKeySpec(password.toCharArray(), salt.toByteArray(Charsets.UTF_8), PBKDF2_ITERATIONS, 256)
        val derived = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        return "$PBKDF2_PREFIX${Base64.getEncoder().encodeToString(derived)}"
    }

    private fun hashLegacyPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt::$password".toByteArray(Charsets.UTF_8)
        val hashed = digest.digest(input)
        return hashed.joinToString("") { "%02x".format(it) }
    }

    private fun encryptGeminiKey(value: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, keystoreKey())
        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        return listOf(
            Base64.getEncoder().encodeToString(cipher.iv),
            Base64.getEncoder().encodeToString(encrypted)
        ).joinToString(".")
    }

    private fun decryptGeminiKey(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return runCatching {
            val parts = raw.split('.', limit = 2)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                keystoreKey(),
                GCMParameterSpec(128, Base64.getDecoder().decode(parts[0]))
            )
            String(cipher.doFinal(Base64.getDecoder().decode(parts[1])), Charsets.UTF_8)
        }.getOrDefault("")
    }

    private fun keystoreKey(): SecretKey {
        val keyStore = java.security.KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE).run {
            init(
                KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .build()
            )
            generateKey()
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return email.contains("@") && email.contains(".") && email.length >= 5
    }

    companion object {
        const val GUEST_EMAIL = "misafir@sofraplan.app"
        private const val PBKDF2_PREFIX = "pbkdf2\$120000\$"
        private const val PBKDF2_ITERATIONS = 120_000
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "sofraplan_gemini_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"

        private fun geminiKey(email: String) = stringPreferencesKey("gemini_api_key_$email")
    }
}
