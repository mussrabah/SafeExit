package game

import Direction
import MazeGrid
import Position
import java.util.Stack

// ==========================================
// NEW: MAZE GENERATOR (Recursive Backtracker)
// ==========================================
object MazeGenerator {

    fun generate(grid: MazeGrid) {
        // 1. Start by filling the grid with walls everywhere
        grid.fillAllWalls()

        // 2. Setup DFS (Depth First Search)
        val stack = Stack<Position>()
        val visited = Array(grid.rows) { BooleanArray(grid.cols) }

        // Start at Top-Left (0,0)
        val start = Position(0, 0)
        visited[0][0] = true
        stack.push(start)

        while (stack.isNotEmpty()) {
            val current = stack.peek()
            val unvisitedNeighbors = getUnvisitedNeighbors(current, grid, visited)

            if (unvisitedNeighbors.isNotEmpty()) {
                // Choose a random neighbor
                val (neighbor, direction) = unvisitedNeighbors.random()

                // Remove the wall between current cell and chosen neighbor
                grid.setWall(current.row, current.col, direction, false)

                // Mark visited and push to stack
                visited[neighbor.row][neighbor.col] = true
                stack.push(neighbor)
            } else {
                // Dead end - backtrack
                stack.pop()
            }
        }
    }

    private fun getUnvisitedNeighbors(
        pos: Position,
        grid: MazeGrid,
        visited: Array<BooleanArray>
    ): List<Pair<Position, Direction>> {
        val list = mutableListOf<Pair<Position, Direction>>()
        val r = pos.row
        val c = pos.col

        // Check Top
        if (r > 0 && !visited[r - 1][c]) list.add(Position(r - 1, c) to Direction.TOP)
        // Check Bottom
        if (r < grid.rows - 1 && !visited[r + 1][c]) list.add(Position(r + 1, c) to Direction.BOTTOM)
        // Check Left
        if (c > 0 && !visited[r][c - 1]) list.add(Position(r, c - 1) to Direction.LEFT)
        // Check Right
        if (c < grid.cols - 1 && !visited[r][c + 1]) list.add(Position(r, c + 1) to Direction.RIGHT)

        return list
    }
}