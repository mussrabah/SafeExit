package game

import kotlin.test.Test
import kotlin.test.assertEquals

class StrategyTest {

    @Test
    fun testTurnLeftPriority() {
        // Setup a 3x3 grid
        val grid = MazeGrid(3, 3)
        // Ensure walls are set up to force logic
        // Let's manually configure walls for cell (1,1)
        // Suppose robot is at (1,1) facing NORTH.
        // Left is WEST.

        // Scenario 1: No wall on WEST (Left) -> Should turn West and move
        grid.cells[1][1].leftWall = false
        val strategy = LeftHandRuleStrategy()

        val (nextPos, nextHeading) = strategy.calculateNextStep(grid, Position(1, 1), Heading.NORTH)

        assertEquals(Heading.WEST, nextHeading)
        assertEquals(Position(1, 0), nextPos)
    }

    @Test
    fun testMoveForwardIfLeftBlocked() {
        // Robot at (1,1) facing NORTH.
        // Wall on WEST (Left), but Open NORTH (Forward)
        val grid = MazeGrid(3, 3)
        grid.cells[1][1].leftWall = true
        grid.cells[1][1].topWall = false

        val strategy = LeftHandRuleStrategy()
        val (nextPos, nextHeading) = strategy.calculateNextStep(grid, Position(1, 1), Heading.NORTH)

        assertEquals(Heading.NORTH, nextHeading)
        assertEquals(Position(0, 1), nextPos)
    }

    @Test
    fun testTurnRightIfLeftAndForwardBlocked() {
        // Robot at (1,1) facing NORTH.
        // Wall on WEST (Left), Wall on NORTH (Forward), Open EAST (Right)
        val grid = MazeGrid(3, 3)
        grid.cells[1][1].leftWall = true
        grid.cells[1][1].topWall = true
        grid.cells[1][1].rightWall = false

        val strategy = LeftHandRuleStrategy()
        val (nextPos, nextHeading) = strategy.calculateNextStep(grid, Position(1, 1), Heading.NORTH)

        assertEquals(Heading.EAST, nextHeading)
        assertEquals(Position(1, 2), nextPos)
    }

    @Test
    fun testTurnBackDeadEnd() {
        // Robot at (1,1) facing NORTH.
        // Wall everywhere except SOUTH (Behind)
        val grid = MazeGrid(3, 3)
        grid.cells[1][1].leftWall = true
        grid.cells[1][1].topWall = true
        grid.cells[1][1].rightWall = true
        grid.cells[1][1].bottomWall = false // Coming from south

        val strategy = LeftHandRuleStrategy()

        // The rule says: Left -> Forward -> Right -> Reverse
        // Left (West) blocked
        // Forward (North) blocked
        // Right (East) blocked
        // Reverse -> South

        // Note: The logic in Strategy.kt for reverse:
        // return Pair(currentPos, currentHeading.reverse())
        // Wait, it just reverses the heading but does NOT move?
        // Let's check the code: returning Pair(currentPos, currentHeading.reverse())
        // Position is currentPos. So it spins in place.

        val (nextPos, nextHeading) = strategy.calculateNextStep(grid, Position(1, 1), Heading.NORTH)

        assertEquals(Heading.SOUTH, nextHeading)
        assertEquals(Position(1, 1), nextPos) // Should not have moved, just turned
    }
}
