package bd.abusaeed.milkywayvpn

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.wireguard.android.backend.BackendException
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.util.concurrent.Executors

/**
 * Minimal owner for the official WireGuard userspace backend.
 * Profile bytes are kept only in app-private storage and are never logged.
 */
class WireGuardController(context: Context) {
    private val appContext = context.applicationContext
    private val backend = GoBackend(appContext)
    private val worker = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "MilkyWay-WireGuard").apply { isDaemon = true }
    }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val profileFile = File(appContext.filesDir, "milkyway-client.conf")
    private val tunnel = object : Tunnel {
        override fun getName(): String = "milkyway"
        override fun onStateChange(newState: Tunnel.State) {
            AppLogger.info(appContext, "WireGuard", "Backend state changed: ${newState.name}")
        }
    }

    fun hasProfile(): Boolean = profileFile.isFile && profileFile.length() > 0

    fun importProfile(uri: Uri, callback: (Boolean, String) -> Unit) {
        worker.execute {
            try {
                val bytes = appContext.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IOException("Unable to read selected file")
                require(bytes.isNotEmpty() && bytes.size <= 256 * 1024) { "Invalid profile size" }
                val config = Config.parse(ByteArrayInputStream(bytes))
                require(config.peers.isNotEmpty()) { "Profile has no peer" }
                val temporary = File(appContext.filesDir, "milkyway-client.conf.tmp")
                temporary.writeBytes(bytes)
                if (profileFile.exists() && !profileFile.delete()) throw IOException("Could not replace profile")
                if (!temporary.renameTo(profileFile)) throw IOException("Could not save profile")
                AppLogger.info(appContext, "WireGuard", "A WireGuard profile was imported and validated")
                post(callback, true, "WireGuard profile imported")
            } catch (_: Exception) {
                AppLogger.warn(appContext, "WireGuard", "Profile import failed validation or could not be stored")
                post(callback, false, "Could not import this WireGuard profile")
            }
        }
    }

    fun connect(callback: (Boolean, String) -> Unit) {
        worker.execute {
            try {
                if (!hasProfile()) throw IOException("No profile")
                val config = profileFile.inputStream().use { Config.parse(it) }
                val state = backend.setState(tunnel, Tunnel.State.UP, config)
                val connected = state == Tunnel.State.UP
                if (connected) AppLogger.info(appContext, "WireGuard", "Backend confirmed tunnel UP")
                post(callback, connected, if (connected) "WireGuard connected" else "Connection did not start")
            } catch (error: BackendException) {
                AppLogger.warn(appContext, "WireGuard", "Backend rejected connection: ${error.reason.name}")
                post(callback, false, when (error.reason) {
                    BackendException.Reason.VPN_NOT_AUTHORIZED -> "VPN permission is required"
                    BackendException.Reason.DNS_RESOLUTION_FAILURE -> "Could not resolve the VPN server"
                    else -> "WireGuard could not connect"
                })
            } catch (_: Exception) {
                AppLogger.warn(appContext, "WireGuard", "Connection failed before tunnel activation")
                post(callback, false, "WireGuard could not connect")
            }
        }
    }

    fun disconnect(callback: (Boolean, String) -> Unit) {
        worker.execute {
            try {
                backend.setState(tunnel, Tunnel.State.DOWN, null)
                AppLogger.info(appContext, "WireGuard", "Tunnel disconnect requested")
                post(callback, true, "WireGuard disconnected")
            } catch (_: Exception) {
                AppLogger.warn(appContext, "WireGuard", "Tunnel disconnect failed")
                post(callback, false, "Could not disconnect WireGuard")
            }
        }
    }

    private fun post(callback: (Boolean, String) -> Unit, success: Boolean, message: String) {
        mainHandler.post { callback(success, message) }
    }
}
