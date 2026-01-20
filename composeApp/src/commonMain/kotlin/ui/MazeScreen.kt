package ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import game.*
import kotlinx.coroutines.delay

@Composable
fun MazeScreen(settings: GameSettings) {
    val rows = 15
    val cols = 15
    val grid = remember { MazeGrid(rows, cols) }
    var refreshTrigger by remember { mutableIntStateOf(0) }
    var gridVersion by remember { mutableIntStateOf(0) } // Track grid content updates

    // Settings
    var currentThemeName by remember { mutableStateOf(settings.loadTheme()) }
    var animationSpeed by remember { mutableFloatStateOf(settings.loadSpeed()) }

    // Themes
    val themeMap =
            mapOf(
                    NeonTheme.name to NeonTheme,
                    ClassicTheme.name to ClassicTheme,
                    MatrixTheme.name to MatrixTheme,
                    ForestTheme.name to ForestTheme,
                    OceanTheme.name to OceanTheme,
                    SunsetTheme.name to SunsetTheme,
                    ClassicTheme.name to CyberpunkTheme
            )
    var currentTheme by remember { mutableStateOf(themeMap[currentThemeName] ?: NeonTheme) }

    // Game State
    var robotPos by remember { mutableStateOf<Position?>(null) }
    var robotHeading by remember { mutableStateOf(Heading.EAST) }
    var isRunning by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Ready") }
    var stepCount by remember { mutableIntStateOf(0) }

    val scope = rememberCoroutineScope()
    val strategy = remember { LeftHandRuleStrategy() }

    // Initialization & Regeneration
    LaunchedEffect(refreshTrigger) {
        MazeGenerator.generate(grid)

        // Explicitly set start and goal (as per Swing blueprint)
        grid.startPos = Position(0, 0)
        grid.goalPos = Position(rows - 1, cols - 1)

        gridVersion++ // Force redraw after generation

        robotPos = grid.startPos
        robotHeading = Heading.EAST
        stepCount = 0
        message = "Ready"
        isRunning = false
    }

    // Game Loop
    LaunchedEffect(isRunning, animationSpeed) {
        if (isRunning) {
            while (isRunning) {
                delay(animationSpeed.toLong())
                // Step Logic
                if (grid.startPos == null || grid.goalPos == null) continue
                val currentPos = robotPos ?: continue

                val nextMove = strategy.calculateNextStep(grid, currentPos, robotHeading)
                robotPos = nextMove.first
                robotHeading = nextMove.second
                stepCount++
                if (robotPos == grid.goalPos) {
                    message = "Goal Reached!"
                    isRunning = false
                } else {
                    message = "Moving..."
                }
            }
        }
    }

    // Handlers
    fun generateNewLevel() {
        refreshTrigger++
    }

    fun resetSimulation() {
        // Ensure startPos is valid (it should be from LaunchedEffect)
        if (grid.startPos == null) {
            grid.startPos = Position(0, 0)
            grid.goalPos = Position(rows - 1, cols - 1)
        }

        robotPos = grid.startPos
        robotHeading = Heading.EAST
        stepCount = 0
        message = "Reset"
        isRunning = false
    }

    fun startSimulation() {
        isRunning = true
    }

    fun stepSimulation() {
        if (grid.startPos == null || grid.goalPos == null) return
        val currentPos = robotPos ?: return
        val nextMove = strategy.calculateNextStep(grid, currentPos, robotHeading)
        robotPos = nextMove.first
        robotHeading = nextMove.second
        stepCount++
        if (robotPos == grid.goalPos) {
            message = "Goal Reached!"
            isRunning = false
        }
    }

    fun controller(currentPos: Position, dr: Int, dc: Int) {
        val nextRow = currentPos.row + dr
        val nextCol = currentPos.col + dc
        if (nextRow !in 0 until rows || nextCol !in 0 until cols) return

        val cell = grid.cells[currentPos.row][currentPos.col]
        val blocked =
                when (robotHeading) {
                    Heading.NORTH -> cell.topWall
                    Heading.SOUTH -> cell.bottomWall
                    Heading.EAST -> cell.rightWall
                    Heading.WEST -> cell.leftWall
                }
        if (!blocked) {
            robotPos = Position(nextRow, nextCol)
            stepCount++
            if (robotPos == grid.goalPos) {
                message = "Solved!"
                isRunning = false
            }
        }
    }

    // Manual Controls
    fun moveForward() {
        val currentPos = robotPos ?: return
        val dr =
                when (robotHeading) {
                    Heading.NORTH -> -1
                    Heading.SOUTH -> 1
                    else -> 0
                }
        val dc =
                when (robotHeading) {
                    Heading.EAST -> 1
                    Heading.WEST -> -1
                    else -> 0
                }
        controller(currentPos, dr, dc)
    }

    fun moveBackward() {
        val currentPos = robotPos ?: return
        // Move backward (opposite to heading)
        val dr =
                when (robotHeading) {
                    Heading.NORTH -> 1
                    Heading.SOUTH -> -1
                    else -> 0
                }
        val dc =
                when (robotHeading) {
                    Heading.EAST -> -1
                    Heading.WEST -> 1
                    else -> 0
                }
        controller(currentPos, dr, dc)
    }

    fun rotateLeft() {
        robotHeading =
                when (robotHeading) {
                    Heading.NORTH -> Heading.WEST
                    Heading.WEST -> Heading.SOUTH
                    Heading.SOUTH -> Heading.EAST
                    Heading.EAST -> Heading.NORTH
                }
    }

    fun rotateRight() {
        robotHeading =
                when (robotHeading) {
                    Heading.NORTH -> Heading.EAST
                    Heading.EAST -> Heading.SOUTH
                    Heading.SOUTH -> Heading.WEST
                    Heading.WEST -> Heading.NORTH
                }
    }

    RobotGameTheme(theme = currentTheme) {
        BoxWithConstraints(
                modifier = Modifier.fillMaxSize().background(currentTheme.backgroundColor)
        ) {
            val isWide = maxWidth >= 600.dp

            if (isWide) {
                // Desktop/Tablet Layout (Row)
                Row(modifier = Modifier.fillMaxSize()) {
                    Sidebar(
                            stepCount = stepCount,
                            status = message,
                            onGenerate = { generateNewLevel() },
                            onStart = { startSimulation() },
                            onStep = { stepSimulation() },
                            onReset = { resetSimulation() },
                            onSpeedChange = {
                                animationSpeed = it
                                settings.saveSpeed(it)
                            },
                            currentSpeed = animationSpeed,
                            currentThemeName = currentTheme.name,
                            onThemeChange = {
                                currentTheme = it
                                currentThemeName = it.name
                                settings.saveTheme(it.name)
                            },
                            isRunning = isRunning,
                            onForward = { moveForward() },
                            onBackward = { moveBackward() },
                            onLeft = { rotateLeft() },
                            onRight = { rotateRight() },
                            onStop = {
                                isRunning = false
                                message = "Stopped"
                            },
                            modifier = Modifier.width(300.dp).fillMaxHeight()
                    )

                    Box(modifier = Modifier.weight(1f).fillMaxHeight().padding(16.dp)) {
                        MazeBoard(
                                grid = grid,
                                robotPos = robotPos,
                                robotHeading = robotHeading,
                                mazeVersion = refreshTrigger,
                                onCellClick = { r, c ->
                                    // Toggle logic could go here
                                },
                                modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            } else {
                // Phone Layout (Column)
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(8.dp)) {
                        MazeBoard(
                                grid = grid,
                                robotPos = robotPos,
                                robotHeading = robotHeading,
                                mazeVersion = refreshTrigger,
                                onCellClick = { _, _ -> },
                                modifier = Modifier.fillMaxSize()
                        )
                    }

                    Sidebar(
                            stepCount = stepCount,
                            status = message,
                            onGenerate = { generateNewLevel() },
                            onStart = { startSimulation() },
                            onStep = { stepSimulation() },
                            onReset = { resetSimulation() },
                            onSpeedChange = {
                                animationSpeed = it
                                settings.saveSpeed(it)
                            },
                            currentSpeed = animationSpeed,
                            currentThemeName = currentTheme.name,
                            onThemeChange = {
                                currentTheme = it
                                currentThemeName = it.name
                                settings.saveTheme(it.name)
                            },
                            isRunning = isRunning,
                            onForward = { moveForward() },
                            onBackward = { moveBackward() },
                            onLeft = { rotateLeft() },
                            onRight = { rotateRight() },
                            onStop = {
                                isRunning = false
                                message = "Stopped"
                            },
                            modifier = Modifier.fillMaxWidth().height(300.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MazeBoard(
        grid: MazeGrid,
        robotPos: Position?,
        robotHeading: Heading,
        mazeVersion: Int,
        onCellClick: (Int, Int) -> Unit,
        modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val rows = grid.rows
        val cols = grid.cols

        // Calculate cell size to fit within available space
        val cellWidth = maxWidth / cols
        val cellHeight = maxHeight / rows
        val cellSize = minOf(cellWidth, cellHeight)

        val boardWidth = cellSize * cols
        val boardHeight = cellSize * rows

        Box(modifier = Modifier.size(boardWidth, boardHeight)) {
            // Draw Grid
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val cell = grid.cells[r][c]
                    // Force read of mazeVersion to ensure recomposition when it changes
                    mazeVersion.let {}

                    MazeCell(
                            topWall = cell.topWall,
                            bottomWall = cell.bottomWall,
                            leftWall = cell.leftWall,
                            rightWall = cell.rightWall,
                            isStart = (r == grid.startPos?.row && c == grid.startPos?.col),
                            isGoal = (r == grid.goalPos?.row && c == grid.goalPos?.col),
                            onCellClick = { _, _ -> onCellClick(r, c) },
                            modifier =
                                    Modifier.size(cellSize)
                                            .align(Alignment.TopStart)
                                            .offset(x = cellSize * c, y = cellSize * r)
                    )
                }
            }

            // Draw Robot
            if (robotPos != null) {
                val density = androidx.compose.ui.platform.LocalDensity.current
                val sizePx = with(density) { cellSize.toPx() }

                AnimatedRobot(
                        row = robotPos.row,
                        col = robotPos.col,
                        heading = robotHeading,
                        cellWidth = sizePx,
                        cellHeight = sizePx,
                        modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
