package game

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
