package game

import java.io.File
import java.util.Properties

actual class GameSettings {
    private val props = Properties()
    private val file = File(System.getProperty("user.home"), ".robot_game_settings")

    init {
        if (file.exists()) {
            props.load(file.inputStream())
        }
    }

    actual fun saveTheme(themeName: String) {
        props.setProperty("theme", themeName)
        save()
    }

    actual fun loadTheme(): String {
        return props.getProperty("theme", "Neon")
    }

    actual fun saveSpeed(speed: Float) {
        props.setProperty("speed", speed.toString())
        save()
    }

    actual fun loadSpeed(): Float {
        return props.getProperty("speed", "300.0").toFloatOrNull() ?: 300f
    }

    private fun save() {
        props.store(file.outputStream(), "Robot Game Settings")
    }
}
