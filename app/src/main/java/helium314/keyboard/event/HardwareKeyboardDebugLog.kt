package helium314.keyboard.event

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import java.io.File

/**
 * Temporary diagnostic log for hardware keyboard debugging.
 * Does not store typed text.
 */
object HardwareKeyboardDebugLog {

    private const val MAX_ENTRIES = 500
    private val entries = mutableListOf<String>()

    @Synchronized
    fun add(message: String) {
        val time = System.currentTimeMillis()
        entries.add("$time | $message")

        while (entries.size > MAX_ENTRIES) {
            entries.removeAt(0)
        }
    }

    @Synchronized
    fun export(context: Context) {
        val report = buildString {
            appendLine("HeliBoard hardware keyboard diagnostic log")
            appendLine("Entries: ${entries.size}")
            appendLine("----------------------------------------")
            entries.forEach { appendLine(it) }
        }

        try {
            val file = File(context.cacheDir, "hardware-keyboard-debug.txt")
            file.writeText(report)

            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE)
                    as ClipboardManager
            clipboard.setPrimaryClip(
                ClipData.newPlainText("HeliBoard diagnostic log", report)
            )

            Toast.makeText(
                context,
                "Журнал скопирован. Файл: ${file.name}",
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Не удалось сохранить журнал: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
