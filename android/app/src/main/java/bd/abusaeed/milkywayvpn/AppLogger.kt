package bd.abusaeed.milkywayvpn

import android.content.Context
import android.net.Uri
import android.os.Build
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Privacy-conscious diagnostic logger. Logs remain in app-private storage.
 * Never pass VPN keys, tunnel configs, credentials, or full IP addresses here.
 */
object AppLogger {
    private const val LOG_FILE = "milkyway-app.log"
    private const val BACKUP_FILE = "milkyway-app.previous.log"
    private const val MAX_BYTES = 512 * 1024L

    @Volatile private var initialized = false

    @Synchronized
    fun initialize(context: Context) {
        if (initialized) return
        initialized = true
        info(context, "AppLogger", "Diagnostics initialized")
        info(context, "Device", "Android \${Build.VERSION.SDK_INT}; \${Build.MANUFACTURER} \${Build.MODEL}")
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            log(context, "FATAL", "UncaughtException", "Uncaught exception on thread \${thread.name}", error)
            previousHandler?.uncaughtException(thread, error)
        }
    }

    fun info(context: Context, tag: String, message: String) = log(context, "INFO", tag, message)
    fun warn(context: Context, tag: String, message: String, error: Throwable? = null) =
        log(context, "WARN", tag, message, error)
    fun error(context: Context, tag: String, message: String, error: Throwable? = null) =
        log(context, "ERROR", tag, message, error)

    @Synchronized
    private fun log(context: Context, level: String, tag: String, message: String, error: Throwable? = null) {
        runCatching {
            val directory = File(context.filesDir, "diagnostics").apply { mkdirs() }
            val file = File(directory, LOG_FILE)
            if (file.exists() && file.length() >= MAX_BYTES) {
                val backup = File(directory, BACKUP_FILE)
                backup.delete()
                file.renameTo(backup)
            }
            val timestamp = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US).format(Date())
            val stack = error?.let {
                StringWriter().also { writer -> it.printStackTrace(PrintWriter(writer)) }.toString()
            }.orEmpty()
            file.appendText("$timestamp [$level] [$tag] $message\${if (stack.isNotBlank()) "\n$stack" else ""}\n")
        }
    }

    fun export(context: Context, destination: Uri): Boolean = runCatching {
        val directory = File(context.filesDir, "diagnostics")
        val current = File(directory, LOG_FILE)
        val previous = File(directory, BACKUP_FILE)
        val header = buildString {
            appendLine("MilkyWay VPN diagnostic export")
            appendLine("Exported: \${SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US).format(Date())}")
            appendLine("App version: \${runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "unknown"}")
            appendLine("Android API: \${Build.VERSION.SDK_INT}")
            appendLine("Device: \${Build.MANUFACTURER} \${Build.MODEL}")
            appendLine("Privacy: app diagnostic events only; VPN private keys and tunnel configuration are not intentionally recorded.")
            appendLine("------------------------------------------------------------")
        }
        context.contentResolver.openOutputStream(destination)?.bufferedWriter()?.use { writer ->
            writer.write(header)
            if (previous.exists()) {
                writer.write("\n--- Previous log (rotated) ---\n")
                writer.write(previous.readText())
            }
            if (current.exists()) {
                writer.write("\n--- Current log ---\n")
                writer.write(current.readText())
            } else {
                writer.write("\nNo app events have been recorded yet.\n")
            }
        } ?: return false
        true
    }.getOrDefault(false)
}
