package game

expect class GameSettings {
    fun saveTheme(themeName: String)
    fun loadTheme(): String
    fun saveSpeed(speed: Float)
    fun loadSpeed(): Float
}
