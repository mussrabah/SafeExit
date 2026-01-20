package game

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
