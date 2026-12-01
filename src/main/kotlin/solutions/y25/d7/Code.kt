package zip.sadan.solutions.y25.d7

import zip.sadan.Solution
import zip.sadan.util.direction.Linear
import zip.sadan.util.twoD.RectangularGrid
import java.io.File

private typealias TInput = List<String>

private enum class Item {
    EMITTER,
    SPACE,
    SPLITTER,
    ;
}

private fun List<String>.parseInput(): RectangularGrid<Item> = RectangularGrid(map {
    it.map {
        when (it) {
            '.' -> Item.SPACE
            'S' -> Item.EMITTER
            '^' -> Item.SPLITTER
            else -> error("invlaid item $it")
        }
    }
})

class Code : Solution<TInput>() {
    override val year: Number = 25
    override val day: Number = 7

    override fun part1(input: TInput): Any? {
        val grid = input.parseInput()
        val startingCoord = grid.getPosOf(Item.EMITTER)!! + Linear.S.toShift()
        
    }

    override fun part2(input: TInput): Any? {
        return ""
    }
}