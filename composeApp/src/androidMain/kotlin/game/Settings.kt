package game

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

actual class GameSettings(private val context: Context) {
    private val prefs: SharedPreferences =
            context.getSharedPreferences("robot_game_settings", Context.MODE_PRIVATE)

    actual fun saveTheme(themeName: String) {
        prefs.edit { putString("theme", themeName) }
    }

    actual fun loadTheme(): String {
        return prefs.getString("theme", "Neon") ?: "Neon"
    }

    actual fun saveSpeed(speed: Float) {
        prefs.edit { putFloat("speed", speed) }
    }

    actual fun loadSpeed(): Float {
        return prefs.getFloat("speed", 300f)
    }
}
