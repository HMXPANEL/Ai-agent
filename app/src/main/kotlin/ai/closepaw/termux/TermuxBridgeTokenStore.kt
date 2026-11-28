package ai.closepaw.termux

import android.content.Context
import java.security.SecureRandom

/**
 * SEC-001: shared-secret token guarding the loopback Termux bridge `/v1/exec`.
 *
 * Without this, any app on the device with INTERNET permission — or a web page
 * opened in any browser (CORS-simple POST, no preflight) — could drive the
 * bridge and run arbitrary bash as Termux's UID. The token is a per-install
 * random 256-bit value; it never leaves the device.
 *
 * Stored in app-private [Context.getSharedPreferences] (app sandbox, backup
 * disabled at the manifest level). It is generated lazily on first use and
 * reused across app restarts so a still-running bridge stays authorized.
 */
class TermuxBridgeTokenStore private constructor(private val context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Synchronized
    fun token(): String {
        prefs.getString(KEY_TOKEN, null)?.takeIf { it.isNotBlank() }?.let { return it }
        val generated = generateToken()
        prefs.edit().putString(KEY_TOKEN, generated).apply()
        return generated
    }

    companion object {
        private const val PREFS_NAME = "termux_bridge"
        private const val KEY_TOKEN = "bridge_token"
        private const val TOKEN_BYTES = 32

        private val instanceLock = Any()
        @Volatile private var instance: TermuxBridgeTokenStore? = null

        fun get(context: Context): TermuxBridgeTokenStore =
            instance ?: synchronized(instanceLock) {
                instance ?: TermuxBridgeTokenStore(context).also { instance = it }
            }

        fun generateToken(): String {
            val bytes = ByteArray(TOKEN_BYTES).also { SecureRandom().nextBytes(it) }
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}

/** Header name shared with the Python bridge. */
internal const val TERMUX_BRIDGE_TOKEN_HEADER = "X-ClosePaw-Token"
