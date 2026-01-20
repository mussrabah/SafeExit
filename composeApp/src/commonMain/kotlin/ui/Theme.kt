package ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// --- Game Theme System ---

@Immutable
data class GameTheme(
        val name: String,
        val wallColor: Color,
        val robotColor: Color,
        val startColor: Color,
        val goalColor: Color,
        val primaryColor: Color,
        val surfaceColor: Color,
        val backgroundColor: Color
)

val LocalGameTheme = staticCompositionLocalOf { NeonTheme }

// --- Presets ---

val NeonTheme =
        GameTheme(
                name = "Neon",
                wallColor = Color(0xFF00E5FF), // Neon Cyan
                robotColor = Color(0xFFFFD700), // Gold
                startColor = Color(0xFF00C853), // Green
                goalColor = Color(0xFFD50000), // Red
                primaryColor = Color(0xFFBB86FC), // Light Purple
                surfaceColor = Color(0xFF1E1E1E),
                backgroundColor = Color(0xFF121212)
        )

val ClassicTheme =
        GameTheme(
                name = "Classic",
                wallColor = Color.Gray,
                robotColor = Color.Blue,
                startColor = Color.Green,
                goalColor = Color.Red,
                primaryColor = Color(0xFF6200EE),
                surfaceColor = Color.White,
                backgroundColor = Color(0xFFEEEEEE)
        )

val MatrixTheme =
        GameTheme(
                name = "Matrix",
                wallColor = Color(0xFF00FF00),
                robotColor = Color(0xFF003300),
                startColor = Color(0xFF00FF00),
                goalColor = Color(0xFF008800),
                primaryColor = Color(0xFF00FF00),
                surfaceColor = Color.Black,
                backgroundColor = Color.Black
        )

val ForestTheme =
        GameTheme(
                name = "Forest",
                wallColor = Color(0xFF2E7D32), // Dark Green
                robotColor = Color(0xFFFF6F00), // Amber
                startColor = Color(0xFF76FF03), // Light Green
                goalColor = Color(0xFFC62828), // Red
                primaryColor = Color(0xFF4CAF50), // Green
                surfaceColor = Color(0xFF1B5E20), // Darker Green
                backgroundColor = Color(0xFF003300) // Deep Green
        )

val OceanTheme =
        GameTheme(
                name = "Ocean",
                wallColor = Color(0xFF00B0FF), // Light Blue
                robotColor = Color(0xFFFFAB40), // Orange
                startColor = Color(0xFF00E676), // Green
                goalColor = Color(0xFFFF1744), // Red
                primaryColor = Color(0xFF0091EA), // Blue
                surfaceColor = Color(0xFF01579B), // Dark Blue
                backgroundColor = Color(0xFF002F6C) // Deep Blue
        )

val SunsetTheme =
        GameTheme(
                name = "Sunset",
                wallColor = Color(0xFFFFD180), // Orange
                robotColor = Color(0xFF6200EA), // Deep Purple
                startColor = Color(0xFF00C853),
                goalColor = Color(0xFFD50000),
                primaryColor = Color(0xFFFF6D00), // Deep Orange
                surfaceColor = Color(0xFF3E2723), // Dark Brown
                backgroundColor = Color(0xFF261815) // Deep Brown
        )

val CyberpunkTheme =
        GameTheme(
                name = "Cyberpunk",
                wallColor = Color(0xFFFF00FF), // Magenta
                robotColor = Color(0xFF00FFFF), // Cyan
                startColor = Color(0xFF76FF03), // Neon Green
                goalColor = Color(0xFFFF1744), // Neon Red
                primaryColor = Color(0xFFD500F9), // Purple
                surfaceColor = Color(0xFF212121),
                backgroundColor = Color(0xFF000000)
        )

// --- Material Theme Integration ---

val Typography =
        Typography(
                bodyLarge =
                        TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Normal,
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                letterSpacing = 0.5.sp
                        ),
                headlineMedium =
                        TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp
                        )
        )

@Composable
fun RobotGameTheme(theme: GameTheme = NeonTheme, content: @Composable () -> Unit) {
        val colorScheme =
                darkColorScheme(
                        primary = theme.primaryColor,
                        background = theme.backgroundColor,
                        surface = theme.surfaceColor,
                        onPrimary = if (theme.name == "Classic") Color.White else Color.Black,
                        onBackground = if (theme.name == "Classic") Color.Black else Color.White,
                        onSurface = if (theme.name == "Classic") Color.Black else Color.White
                )

        CompositionLocalProvider(LocalGameTheme provides theme) {
                MaterialTheme(
                        colorScheme = colorScheme,
                        typography =
                                Typography.copy(
                                        headlineMedium =
                                                Typography.headlineMedium.copy(
                                                        color = theme.primaryColor
                                                )
                                ),
                        content = content
                )
        }
}
