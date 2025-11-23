import java.awt.*
import java.awt.event.*
import java.awt.geom.Path2D
import javax.swing.*
import kotlin.math.min

// ==========================================
// 1. DATA MODEL & ENUMS
// ==========================================

enum class Heading {
    NORTH, EAST, SOUTH, WEST;

    fun turnLeft(): Heading = when(this) {
        NORTH -> WEST; WEST -> SOUTH; SOUTH -> EAST; EAST -> NORTH
    }
    fun turnRight(): Heading = when(this) {
        NORTH -> EAST; EAST -> SOUTH; SOUTH -> WEST; WEST -> NORTH
    }
    fun reverse(): Heading = when(this) {
        NORTH -> SOUTH; SOUTH -> NORTH; EAST -> WEST; WEST -> EAST
    }
}

enum class Direction { TOP, BOTTOM, LEFT, RIGHT }

data class Position(val row: Int, val col: Int)

class Cell(val row: Int, val col: Int) {
    var topWall = false
    var bottomWall = false
    var leftWall = false
    var rightWall = false
}

class MazeGrid(val rows: Int, val cols: Int) {
    val cells = Array(rows) { r -> Array(cols) { c -> Cell(r, c) } }
    var startPos: Position? = null
    var goalPos: Position? = null

    fun toggleWall(r: Int, c: Int, dir: Direction) {
        val currentState = getWallState(r, c, dir)
        setWall(r, c, dir, !currentState)
    }

    fun setWall(r: Int, c: Int, dir: Direction, isWall: Boolean) {
        if (r !in 0 until rows || c !in 0 until cols) return
        val cell = cells[r][c]

        when (dir) {
            Direction.TOP -> {
                cell.topWall = isWall
                if (r > 0) cells[r - 1][c].bottomWall = isWall
            }
            Direction.BOTTOM -> {
                cell.bottomWall = isWall
                if (r < rows - 1) cells[r + 1][c].topWall = isWall
            }
            Direction.LEFT -> {
                cell.leftWall = isWall
                if (c > 0) cells[r][c - 1].rightWall = isWall
            }
            Direction.RIGHT -> {
                cell.rightWall = isWall
                if (c < cols - 1) cells[r][c + 1].leftWall = isWall
            }
        }
    }

    private fun getWallState(r: Int, c: Int, dir: Direction): Boolean {
        val cell = cells[r][c]
        return when(dir) {
            Direction.TOP -> cell.topWall
            Direction.BOTTOM -> cell.bottomWall
            Direction.LEFT -> cell.leftWall
            Direction.RIGHT -> cell.rightWall
        }
    }

    fun fillAllWalls() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                cells[r][c].topWall = true
                cells[r][c].bottomWall = true
                cells[r][c].leftWall = true
                cells[r][c].rightWall = true
            }
        }
    }
}

// ==========================================
// 2. NAVIGATION STRATEGY
// ==========================================

interface NavigationStrategy {
    fun calculateNextStep(
        grid: MazeGrid,
        currentPos: Position,
        currentHeading: Heading
    ): Pair<Position, Heading>
}

class LeftHandRuleStrategy : NavigationStrategy {

    override fun calculateNextStep(
        grid: MazeGrid,
        currentPos: Position,
        currentHeading: Heading
    ): Pair<Position, Heading> {

        val r = currentPos.row
        val c = currentPos.col
        val cell = grid.cells[r][c]

        val leftHeading = currentHeading.turnLeft()
        if (!isWallBlocking(cell, leftHeading)) return move(r, c, leftHeading)

        if (!isWallBlocking(cell, currentHeading)) return move(r, c, currentHeading)

        val rightHeading = currentHeading.turnRight()
        if (!isWallBlocking(cell, rightHeading)) return move(r, c, rightHeading)

        return Pair(currentPos, currentHeading.reverse())
    }

    private fun isWallBlocking(cell: Cell, dir: Heading): Boolean {
        return when (dir) {
            Heading.NORTH -> cell.topWall
            Heading.SOUTH -> cell.bottomWall
            Heading.WEST  -> cell.leftWall
            Heading.EAST  -> cell.rightWall
        }
    }

    private fun move(r: Int, c: Int, dir: Heading): Pair<Position, Heading> {
        val newPos = when (dir) {
            Heading.NORTH -> Position(r - 1, c)
            Heading.SOUTH -> Position(r + 1, c)
            Heading.WEST  -> Position(r, c - 1)
            Heading.EAST  -> Position(r, c + 1)
        }
        return Pair(newPos, dir)
    }
}

// ==========================================
// 3. MAZE GENERATOR
// ==========================================

object MazeGenerator {
    fun generate(grid: MazeGrid) {
        grid.fillAllWalls()
        val stack = java.util.Stack<Position>()
        val visited = Array(grid.rows) { BooleanArray(grid.cols) }

        val start = Position(0, 0)
        visited[0][0] = true
        stack.push(start)

        while (stack.isNotEmpty()) {
            val current = stack.peek()
            val unvisitedNeighbors = getUnvisitedNeighbors(current, grid, visited)

            if (unvisitedNeighbors.isNotEmpty()) {
                val (neighbor, direction) = unvisitedNeighbors.random()
                grid.setWall(current.row, current.col, direction, false)
                visited[neighbor.row][neighbor.col] = true
                stack.push(neighbor)
            } else {
                stack.pop()
            }
        }
    }

    private fun getUnvisitedNeighbors(pos: Position, grid: MazeGrid, visited: Array<BooleanArray>): List<Pair<Position, Direction>> {
        val list = mutableListOf<Pair<Position, Direction>>()
        val r = pos.row
        val c = pos.col
        if (r > 0 && !visited[r - 1][c]) list.add(Position(r - 1, c) to Direction.TOP)
        if (r < grid.rows - 1 && !visited[r + 1][c]) list.add(Position(r + 1, c) to Direction.BOTTOM)
        if (c > 0 && !visited[r][c - 1]) list.add(Position(r, c - 1) to Direction.LEFT)
        if (c < grid.cols - 1 && !visited[r][c + 1]) list.add(Position(r, c + 1) to Direction.RIGHT)
        return list
    }
}

// ==========================================
// 4. UI VIEW (RESPONSIVE)
// ==========================================

class MazePanel(val grid: MazeGrid) : JPanel() {

    private var robotPosition: Position? = null
    private var robotHeading: Heading = Heading.EAST

    init {
        background = Color.WHITE

        // Mouse Listener with Responsive Logic
        addMouseListener(object : MouseAdapter() {
            override fun mouseClicked(e: MouseEvent) {
                // Calculate dynamic cell size based on current panel size
                val cellW = width.toDouble() / grid.cols
                val cellH = height.toDouble() / grid.rows

                // Determine Grid Coordinates
                val c = (e.x / cellW).toInt()
                val r = (e.y / cellH).toInt()

                if (r !in 0 until grid.rows || c !in 0 until grid.cols) return

                // Determine relative click position (Normalized 0.0 to 1.0)
                // This ensures logic works even if cells are rectangular
                val localX = e.x - (c * cellW)
                val localY = e.y - (r * cellH)
                val normX = localX / cellW
                val normY = localY / cellH

                // Center Zone (approx middle 50%)
                if (normX in 0.25..0.75 && normY in 0.25..0.75) {
                    val currentStart = grid.startPos
                    val currentGoal = grid.goalPos
                    val clicked = Position(r, c)

                    if (clicked == currentStart) {
                        grid.startPos = null
                        grid.goalPos = clicked
                    } else if (clicked == currentGoal) {
                        grid.goalPos = null
                    } else {
                        if (grid.startPos == null) grid.startPos = clicked
                        else if (grid.goalPos == null) grid.goalPos = clicked
                    }
                    repaint()
                    return
                }

                // Edge Detection using Normalized Coordinates (Works for Rectangles too)
                // Logic: Divide cell into 4 quadrants via diagonals
                val isTop = normY < normX && normY < (1.0 - normX)
                val isBottom = normY > normX && normY > (1.0 - normX)
                val isLeft = normX < normY && normX < (1.0 - normY)
                val isRight = normX > normY && normX > (1.0 - normY)

                if (isTop) grid.toggleWall(r, c, Direction.TOP)
                if (isBottom) grid.toggleWall(r, c, Direction.BOTTOM)
                if (isLeft) grid.toggleWall(r, c, Direction.LEFT)
                if (isRight) grid.toggleWall(r, c, Direction.RIGHT)

                repaint()
            }
        })

        // Important: Handle Resize to repaint immediately
        addComponentListener(object : ComponentAdapter() {
            override fun componentResized(e: ComponentEvent?) {
                repaint()
            }
        })
    }

    fun setRobotVisual(pos: Position?, heading: Heading) {
        robotPosition = pos
        robotHeading = heading
        repaint() // Triggers paintComponent with new size
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        val g2 = g as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)

        // DYNAMIC SIZE CALCULATION
        val cellW = width.toDouble() / grid.cols
        val cellH = height.toDouble() / grid.rows

        // 1. Draw Grid Lines
        g2.color = Color(240, 240, 240)
        for (r in 0..grid.rows) {
            val y = (r * cellH).toInt()
            g2.drawLine(0, y, width, y)
        }
        for (c in 0..grid.cols) {
            val x = (c * cellW).toInt()
            g2.drawLine(x, 0, x, height)
        }

        // 2. Draw Start
        grid.startPos?.let {
            drawItemStandard(g2, it, Color(100, 200, 100), "S", cellW, cellH)
        }

        // 3. Draw Goal (Flag)
        grid.goalPos?.let { pos ->
            drawFlagShape(g2, pos, cellW, cellH)
        }

        // 4. Draw Walls
        g2.stroke = BasicStroke(4f) // You can make this dynamic too if you want: max(2f, (min(cellW,cellH)/10).toFloat())
        g2.color = Color(50, 50, 50)

        for (r in 0 until grid.rows) {
            for (c in 0 until grid.cols) {
                val cell = grid.cells[r][c]
                val x = (c * cellW).toInt()
                val y = (r * cellH).toInt()
                val w = cellW.toInt() + 1 // +1 to fix pixel gaps
                val h = cellH.toInt() + 1

                if (cell.topWall) g2.drawLine(x, y, x + w, y)
                if (cell.bottomWall) g2.drawLine(x, y + h, x + w, y + h)
                if (cell.leftWall) g2.drawLine(x, y, x, y + h)
                if (cell.rightWall) g2.drawLine(x + w, y, x + w, y + h)
            }
        }

        // 5. Draw Robot
        drawRobotShape(g2, cellW, cellH)
    }

    private fun drawRobotShape(g2: Graphics2D, cellW: Double, cellH: Double) {
        val pos = robotPosition ?: return

        // Calculate center based on dynamic cells
        val cx = (pos.col * cellW) + cellW / 2.0
        val cy = (pos.row * cellH) + cellH / 2.0

        // Size should fit in the smallest dimension to keep aspect ratio
        val size = min(cellW, cellH) * 0.7

        val angleRad = when (robotHeading) {
            Heading.EAST -> 0.0
            Heading.SOUTH -> Math.PI / 2.0
            Heading.WEST -> Math.PI
            Heading.NORTH -> -Math.PI / 2.0
        }

        val oldTransform = g2.transform
        g2.translate(cx, cy)
        g2.rotate(angleRad)

        // Draw Body (Centered)
        val rHalf = size / 2.0
        g2.color = Color(50, 80, 180)
        g2.fillRoundRect((-rHalf).toInt(), (-rHalf).toInt(), size.toInt(), size.toInt(), 8, 8)

        // Draw Visor
        g2.color = Color.CYAN
        val visorW = size * 0.25
        val visorH = size * 0.6
        g2.fillRect((rHalf - visorW).toInt(), (-visorH/2).toInt(), visorW.toInt(), visorH.toInt())

        // Draw Outline
        g2.color = Color(30, 50, 120)
        g2.drawRoundRect((-rHalf).toInt(), (-rHalf).toInt(), size.toInt(), size.toInt(), 8, 8)

        g2.transform = oldTransform
    }

    private fun drawFlagShape(g2: Graphics2D, pos: Position, cellW: Double, cellH: Double) {
        val cx = (pos.col * cellW).toInt()
        val cy = (pos.row * cellH).toInt()

        // Keep padding relative or fixed
        val padX = (cellW * 0.2).toInt()
        val padY = (cellH * 0.1).toInt()
        val actualH = (cellH - padY*2).toInt()

        // Pole
        g2.color = Color.BLACK
        g2.stroke = BasicStroke(3f)
        g2.drawLine(cx + padX, cy + padY + actualH, cx + padX, cy + padY)

        // Flag
        val path = Path2D.Double()
        path.moveTo((cx + padX).toDouble(), (cy + padY).toDouble())
        path.lineTo((cx + cellW - padX).toDouble(), (cy + padY + actualH/3.0))
        path.lineTo((cx + padX).toDouble(), (cy + padY + actualH/1.5))
        path.closePath()

        g2.color = Color.RED
        g2.fill(path)
    }

    private fun drawItemStandard(g2: Graphics2D, pos: Position, color: Color, text: String, cellW: Double, cellH: Double) {
        val x = (pos.col * cellW).toInt()
        val y = (pos.row * cellH).toInt()
        val w = cellW.toInt()
        val h = cellH.toInt()

        val pad = min(w, h) / 4

        g2.color = color
        g2.fillRect(x + pad, y + pad, w - pad*2, h - pad*2)

        g2.color = Color.WHITE
        g2.font = Font("Arial", Font.BOLD, (min(w, h)/2))
        val metrics = g2.fontMetrics
        val tx = x + (w - metrics.stringWidth(text)) / 2
        val ty = y + ((h - metrics.height) / 2) + metrics.ascent
        g2.drawString(text, tx, ty)
    }
}

// ==========================================
// 5. MAIN APP
// ==========================================

class RobotMazeApp : JFrame("Responsive Robot Maze") {
    private val grid = MazeGrid(15, 15)
    private val mazePanel = MazePanel(grid) // No size passed here

    private val strategy: NavigationStrategy = LeftHandRuleStrategy()
    private var animationTimer: Timer? = null

    private var currentRobotPos: Position? = null
    private var currentRobotHeading = Heading.EAST

    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        layout = BorderLayout()

        // Start with a reasonable size, but allow resizing
        mazePanel.preferredSize = Dimension(600, 600)
        add(mazePanel, BorderLayout.CENTER)

        val controlPanel = JPanel()
        val startBtn = JButton("Start Simulation")
        val genBtn = JButton("New Random Maze")

        startBtn.addActionListener { startSimulation() }
        genBtn.addActionListener { generateNewLevel() }

        controlPanel.add(genBtn)
        controlPanel.add(startBtn)
        add(controlPanel, BorderLayout.SOUTH)

        pack()
        setLocationRelativeTo(null)
        isVisible = true

        generateNewLevel()
    }

    private fun generateNewLevel() {
        animationTimer?.stop()
        MazeGenerator.generate(grid)

        grid.startPos = Position(0, 0)
        grid.goalPos = Position(grid.rows - 1, grid.cols - 1)

        currentRobotPos = grid.startPos
        currentRobotHeading = Heading.EAST
        mazePanel.setRobotVisual(currentRobotPos, currentRobotHeading)

        repaint()
    }

    private fun startSimulation() {
        if (grid.startPos == null || grid.goalPos == null) return

        currentRobotPos = grid.startPos
        currentRobotHeading = Heading.EAST
        mazePanel.setRobotVisual(currentRobotPos, currentRobotHeading)

        animationTimer?.stop()

        animationTimer = Timer(500) { evt ->
            val pos = currentRobotPos ?: return@Timer

            if (pos == grid.goalPos) {
                (evt.source as Timer).stop()
                JOptionPane.showMessageDialog(this, "Maze Solved!")
                return@Timer
            }

            val (nextPos, nextHeading) = strategy.calculateNextStep(grid, pos, currentRobotHeading)

            if (nextPos.row !in 0 until grid.rows || nextPos.col !in 0 until grid.cols) {
                (evt.source as Timer).stop()
                return@Timer
            }

            currentRobotPos = nextPos
            currentRobotHeading = nextHeading
            mazePanel.setRobotVisual(currentRobotPos, currentRobotHeading)
        }

        animationTimer?.start()
    }
}

fun main() {
    try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
    } catch (e: Exception) {}

    SwingUtilities.invokeLater {
        RobotMazeApp()
    }
}