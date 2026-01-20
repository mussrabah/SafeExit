package ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import game.Heading

@Composable
fun GameButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
        val theme = LocalGameTheme.current
        Button(
                onClick = onClick,
                colors =
                        ButtonDefaults.buttonColors(
                                containerColor = theme.primaryColor,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                elevation =
                        ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 2.dp
                        ),
                modifier = modifier.padding(vertical = 4.dp)
        ) { Text(text = text, fontWeight = FontWeight.Bold) }
}

@Composable
fun ControlPad(
        onForward: () -> Unit,
        onBackward: () -> Unit,
        onLeft: () -> Unit,
        onRight: () -> Unit,
        onStop: () -> Unit,
        modifier: Modifier = Modifier
) {
        val theme = LocalGameTheme.current
        androidx.compose.foundation.layout.Column(
                modifier = modifier,
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
                // Forward
                ControlButton(icon = "▲", onClick = onForward, theme = theme)

                androidx.compose.foundation.layout.Row(
                        horizontalArrangement =
                                androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                        ControlButton(icon = "◀", onClick = onLeft, theme = theme)
                        // Stop Button (Center)
                        Button(
                                onClick = onStop,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                shape = androidx.compose.foundation.shape.CircleShape,
                                modifier = Modifier.size(50.dp),
                                contentPadding = PaddingValues(0.dp)
                        ) { Text("■", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                        ControlButton(icon = "▶", onClick = onRight, theme = theme)
                }

                // Backward
                ControlButton(icon = "▼", onClick = onBackward, theme = theme)
        }
}

@Composable
fun ControlButton(icon: String, onClick: () -> Unit, theme: GameTheme) {
        Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                modifier = Modifier.size(50.dp),
                contentPadding = PaddingValues(0.dp)
        ) { Text(icon, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun MazeCell(
        topWall: Boolean,
        bottomWall: Boolean,
        leftWall: Boolean,
        rightWall: Boolean,
        isStart: Boolean,
        isGoal: Boolean,
        onCellClick: (Float, Float) -> Unit,
        modifier: Modifier = Modifier
) {
        val theme = LocalGameTheme.current
        val wallColor = theme.wallColor
        val emptyColor = Color.Transparent

        val topColor by animateColorAsState(if (topWall) wallColor else emptyColor)
        val bottomColor by animateColorAsState(if (bottomWall) wallColor else emptyColor)
        val leftColor by animateColorAsState(if (leftWall) wallColor else emptyColor)
        val rightColor by animateColorAsState(if (rightWall) wallColor else emptyColor)

        Box(
                modifier =
                        modifier.fillMaxSize()
                                .background(Color.Transparent)
                                .clickable { /* Handled by Canvas tap detection if needed, or pass up */
                                }
        ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val strokeWidth = 4.dp.toPx()

                        // Draw Start/Goal
                        if (isStart) {
                                drawCircle(
                                        color = theme.startColor,
                                        radius = w / 4,
                                        center = center
                                )
                        }
                        if (isGoal) {
                                // Draw Flag
                                val path =
                                        Path().apply {
                                                moveTo(w * 0.3f, h * 0.8f)
                                                lineTo(w * 0.3f, h * 0.2f)
                                                lineTo(w * 0.8f, h * 0.35f)
                                                lineTo(w * 0.3f, h * 0.5f)
                                                close()
                                        }
                                drawPath(path, color = theme.goalColor)
                                drawLine(
                                        color = Color.White,
                                        start = Offset(w * 0.3f, h * 0.2f),
                                        end = Offset(w * 0.3f, h * 0.8f),
                                        strokeWidth = 2.dp.toPx()
                                )
                        }

                        // Draw Walls
                        if (topColor != emptyColor)
                                drawLine(topColor, Offset(0f, 0f), Offset(w, 0f), strokeWidth)
                        if (bottomColor != emptyColor)
                                drawLine(bottomColor, Offset(0f, h), Offset(w, h), strokeWidth)
                        if (leftColor != emptyColor)
                                drawLine(leftColor, Offset(0f, 0f), Offset(0f, h), strokeWidth)
                        if (rightColor != emptyColor)
                                drawLine(rightColor, Offset(w, 0f), Offset(w, h), strokeWidth)
                }
        }
}

@Composable
fun AnimatedRobot(
        row: Int,
        col: Int,
        heading: Heading,
        cellWidth: Float,
        cellHeight: Float,
        modifier: Modifier = Modifier
) {
        val theme = LocalGameTheme.current
        val targetOffset = Offset(col * cellWidth, row * cellHeight)
        val animatedOffset by
                androidx.compose.animation.core.animateOffsetAsState(
                        targetValue = targetOffset,
                        animationSpec = androidx.compose.animation.core.tween(durationMillis = 300)
                )

        Box(modifier = modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = cellWidth
                        val h = cellHeight
                        val robotSize = minOf(w, h) * 0.7f

                        val rotation =
                                when (heading) {
                                        Heading.EAST -> 0f
                                        Heading.SOUTH -> 90f
                                        Heading.WEST -> 180f
                                        Heading.NORTH -> 270f
                                }

                        val cx = animatedOffset.x + w / 2
                        val cy = animatedOffset.y + h / 2

                        rotate(rotation, pivot = Offset(cx, cy)) {
                                // Body
                                drawRect(
                                        color = theme.robotColor,
                                        topLeft = Offset(cx - robotSize / 2, cy - robotSize / 2),
                                        size =
                                                androidx.compose.ui.geometry.Size(
                                                        robotSize,
                                                        robotSize
                                                )
                                )
                                // Visor
                                drawRect(
                                        color = Color.Cyan,
                                        topLeft = Offset(cx + robotSize / 4, cy - robotSize * 0.3f),
                                        size =
                                                androidx.compose.ui.geometry.Size(
                                                        robotSize * 0.2f,
                                                        robotSize * 0.6f
                                                )
                                )
                                // Outline
                                drawRect(
                                        color = Color.Black,
                                        topLeft = Offset(cx - robotSize / 2, cy - robotSize / 2),
                                        size =
                                                androidx.compose.ui.geometry.Size(
                                                        robotSize,
                                                        robotSize
                                                ),
                                        style = Stroke(width = 2.dp.toPx())
                                )
                        }
                }
        }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Sidebar(
        stepCount: Int,
        status: String,
        onGenerate: () -> Unit,
        onStart: () -> Unit,
        onStep: () -> Unit,
        onReset: () -> Unit,
        onSpeedChange: (Float) -> Unit,
        currentSpeed: Float,
        currentThemeName: String,
        onThemeChange: (GameTheme) -> Unit,
        isRunning: Boolean,
        // Manual Controls
        onForward: () -> Unit,
        onBackward: () -> Unit,
        onLeft: () -> Unit,
        onRight: () -> Unit,
        onStop: () -> Unit,
        modifier: Modifier = Modifier
) {
        val theme = LocalGameTheme.current
        androidx.compose.foundation.layout.Column(
                modifier =
                        modifier.background(theme.surfaceColor)
                                .padding(16.dp)
                                .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
        ) {
                Text(
                        text = "CONTROLS",
                        style = MaterialTheme.typography.titleMedium,
                        color = theme.primaryColor
                )

                GameButton(
                        text = "New Maze",
                        onClick = onGenerate,
                        modifier = Modifier.fillMaxWidth()
                )

                if (isRunning) {
                        Text("Running...", color = theme.primaryColor, fontWeight = FontWeight.Bold)
                        GameButton(
                                text = "STOP",
                                onClick = onStop,
                                modifier = Modifier.fillMaxWidth()
                        )
                } else {
                        GameButton(
                                text = "Start Run",
                                onClick = onStart,
                                modifier = Modifier.fillMaxWidth()
                        )
                        GameButton(
                                text = "Step",
                                onClick = onStep,
                                modifier = Modifier.fillMaxWidth()
                        )
                        GameButton(
                                text = "Reset",
                                onClick = onReset,
                                modifier = Modifier.fillMaxWidth()
                        )
                }

                HorizontalDivider(color = Color.Gray)

                Text("MANUAL", style = MaterialTheme.typography.titleSmall, color = Color.Gray)
                ControlPad(
                        onForward = onForward,
                        onBackward = onBackward,
                        onLeft = onLeft,
                        onRight = onRight,
                        onStop = onStop
                )

                HorizontalDivider(color = Color.Gray)

                Text("Speed: ${currentSpeed.toInt()}ms", color = Color.Gray)
                Slider(
                        value = currentSpeed,
                        onValueChange = onSpeedChange,
                        valueRange = 50f..1000f,
                        steps = 19
                )

                HorizontalDivider(color = Color.Gray)

                Text("THEME: $currentThemeName", color = theme.primaryColor)

                // Theme Grid
                val themes =
                        listOf(
                                "Neon" to NeonTheme,
                                "Classic" to ClassicTheme,
                                "Matrix" to MatrixTheme,
                                "Forest" to ui.ForestTheme,
                                "Ocean" to ui.OceanTheme,
                                "Sunset" to ui.SunsetTheme,
                                "Cyber" to ui.CyberpunkTheme
                        )

                // Simple FlowRow-like layout manually
                FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                                androidx.compose.foundation.layout.Arrangement.SpaceEvenly,
                        verticalArrangement =
                                androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) { themes.forEach { (name, t) -> ThemeButton(name, t, onThemeChange) } }

                HorizontalDivider(color = Color.Gray)

                Text(
                        text = "STATS",
                        style = MaterialTheme.typography.titleMedium,
                        color = theme.primaryColor
                )

                StatItem(label = "Status", value = status)
                StatItem(label = "Steps", value = stepCount.toString())
        }
}

@Composable
fun ThemeButton(name: String, theme: GameTheme, onSelect: (GameTheme) -> Unit) {
        Button(
                onClick = { onSelect(theme) },
                colors = ButtonDefaults.buttonColors(containerColor = theme.primaryColor),
                modifier = Modifier.size(40.dp),
                contentPadding = PaddingValues(0.dp)
        ) {
                // Empty or Icon
        }
}

@Composable
fun StatItem(label: String, value: String) {
        androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
        ) {
                Text(text = label, color = Color.LightGray)
                Text(
                        text = value,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                )
        }
}
