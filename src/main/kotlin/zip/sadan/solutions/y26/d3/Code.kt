package zip.sadan.solutions.y26.d3

import zip.sadan.Solution
import zip.sadan.util.collections.list.toCharList
import zip.sadan.util.debug.Solved
import zip.sadan.util.twoD.Coord
import zip.sadan.util.twoD.RectangularGrid
import zip.sadan.util.twoD.RectangularGrid.Companion.forEachWithCoord
import kotlin.math.min

private typealias TInput = List<String>

private enum class Tile {
    Tree, Ground, ;

    override fun toString(): String = when (this) {
        Tree -> "#"
        Ground -> "."
    }

    companion object {
        fun parse(input: Char): Tile = when (input) {
            '#' -> Tree
            '.' -> Ground
            else -> throw IllegalArgumentException("unknown input: $input")
        }
    }
}

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 3

    private fun TInput.parse(): RectangularGrid<Tile> = RectangularGrid(map {
        it
            .toCharList()
            .map(Tile::parse)
    })


    @Solved("281")
    override fun part1(input: TInput): Any? {
        val grid = input.parse()
        var count = 0;
        grid.forEachWithCoord { coord, tile ->
            if (tile != Tile.Tree) {
                return@forEachWithCoord
            }
            for (i in 1..min(width - 1 - coord.x, height - 1 - coord.y)) {
                val trShift = Coord(i, 0)
                val blShift = Coord(0, i)
                val brShift = Coord(i, i)
                if (arrayOf(trShift, blShift, brShift).all {
                        val c = coord + it;
                        c in this && this[c] == Tile.Tree
                    }) {
                    ++count;
                }
            }
        }
        return count
    }

    override fun part2(input: TInput): Any? {
        return ""
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}