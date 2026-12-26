package app.ojas.planner.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import app.ojas.planner.data.remote.OjasAuthSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Stores Ojas authentication JWT & refresh tokens encrypted at rest via
 * Android Keystore (AES-256-GCM). Never logs tokens or passwords.
 */
class AuthSessionStore(context: Context) {
    private val prefs: SharedPreferences? = createEncryptedPrefs(context)

    private fun createEncryptedPrefs(context: Context): SharedPreferences? {
        fun open(): SharedPreferences {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            return EncryptedSharedPreferences.create(
                context,
                PREF_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
        }
        return runCatching { open() }.recoverCatching {
            // Reset corrupted keyset cleanly instead of downgrading to plaintext SharedPreferences.
            context.deleteSharedPreferences(PREF_NAME)
            open()
        }.getOrNull()
    }

    private val _session = MutableStateFlow(loadSession())
    val sessionFlow: StateFlow<OjasAuthSession?> = _session.asStateFlow()

    private val _guestMode = MutableStateFlow(prefs?.getBoolean(KEY_GUEST, false) ?: false)
    val guestModeFlow: StateFlow<Boolean> = _guestMode.asStateFlow()

    private val _lastServerUpdatedAt = MutableStateFlow(prefs?.getString(KEY_SERVER_TS, null))
    val lastServerUpdatedAtFlow: StateFlow<String?> = _lastServerUpdatedAt.asStateFlow()

    private fun loadSession(): OjasAuthSession? {
        val store = prefs ?: return null
        val uid = store.getString(KEY_UID, null) ?: return null
        val access = store.getString(KEY_ACCESS, null) ?: return null
        val refresh = store.getString(KEY_REFRESH, null) ?: return null
        return OjasAuthSession(
            userId = uid,
            email = store.getString(KEY_EMAIL, "") ?: "",
            displayName = store.getString(KEY_NAME, "") ?: "",
            accessToken = access,
            refreshToken = refresh,
            expiresAtEpochSec = store.getLong(KEY_EXPIRES, 0L),
        )
    }

    fun saveSession(session: OjasAuthSession) {
        prefs?.edit()
            ?.putString(KEY_UID, session.userId)
            ?.putString(KEY_EMAIL, session.email)
            ?.putString(KEY_NAME, session.displayName)
            ?.putString(KEY_ACCESS, session.accessToken)
            ?.putString(KEY_REFRESH, session.refreshToken)
            ?.putLong(KEY_EXPIRES, session.expiresAtEpochSec)
            ?.putBoolean(KEY_GUEST, false)
            ?.apply()
        _session.value = session
        _guestMode.value = false
    }

    fun setGuestMode(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_GUEST, enabled)?.apply()
        _guestMode.value = enabled
    }

    fun saveLastServerUpdatedAt(iso: String?) {
        prefs?.edit()?.putString(KEY_SERVER_TS, iso)?.apply()
        _lastServerUpdatedAt.value = iso
    }

    fun clearSession() {
        prefs?.edit()
            ?.remove(KEY_UID)
            ?.remove(KEY_EMAIL)
            ?.remove(KEY_NAME)
            ?.remove(KEY_ACCESS)
            ?.remove(KEY_REFRESH)
            ?.remove(KEY_EXPIRES)
            ?.remove(KEY_SERVER_TS)
            ?.putBoolean(KEY_GUEST, false)
            ?.apply()
        _session.value = null
        _guestMode.value = false
        _lastServerUpdatedAt.value = null
    }

    private companion object {
        const val PREF_NAME = "ojas_secure_auth"
        const val KEY_UID = "uid"
        const val KEY_EMAIL = "email"
        const val KEY_NAME = "name"
        const val KEY_ACCESS = "access_token"
        const val KEY_REFRESH = "refresh_token"
        const val KEY_EXPIRES = "expires_at"
        const val KEY_GUEST = "guest_mode"
        const val KEY_SERVER_TS = "last_server_updated_at"
    }
}
