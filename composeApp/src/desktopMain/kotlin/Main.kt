import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import game.GameSettings
import ui.MazeScreen
import ui.RobotGameTheme

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Robot Maze (Compose)") {
        val settings = GameSettings()
        RobotGameTheme { MazeScreen(settings) }
    }
}
