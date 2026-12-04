package zip.sadan.solutions.y26.d3

import zip.sadan.Solution
import zip.sadan.util.collections.list.toCharList
import zip.sadan.util.debug.Solved
import zip.sadan.util.direction.Quadrant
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

private class Forest(l: List<List<Tile>>) : RectangularGrid<Tile>(l) {
    /**
     * top left -> length -> coord?
     */
    private val treeCache = hashMapOf<Coord, MutableMap<Int, Coord?>>();

    /**
     * returns the top left coord if there is a square with a corner at [c] with a length of [l]
     *
     * if there is no coord, returns null
     */
    private fun findSquareAt(c: Coord, l: Int, q: Quadrant) {
        val trShift = Coord(l, 0);
        val blShift = Coord(0, l);
        val brShift = Coord(l, l);
        val tl = when (q) {
            Quadrant.I -> c - trShift
            Quadrant.II -> c
            Quadrant.III -> c - blShift
            Quadrant.IV -> c - brShift
        };
        if (tl in this
            && this[tl] == Tile.Tree
            && l !in treeCache.getOrPut(tl, ::hashMapOf)
        ) {
            treeCache[tl]!![l] = if (arrayOf(trShift, blShift, brShift).all {
                    val c = tl + it;
                    c in this && this[c] == Tile.Tree
                }) {
                tl
            } else {
                null
            }
        }
    }

    fun cacheSquaresAt(c: Coord) {
        for (i in 1..min(width - 1 - c.x, height - 1 - c.y)) {
            findSquareAt(c, i, Quadrant.II)
        }
        for (i in 1..min(c.x, c.y)) {
            findSquareAt(c, i, Quadrant.IV)
        }
        for (i in 1..min(c.x, height - 1 - c.y)) {
            findSquareAt(c, i, Quadrant.I)
        }
        for (i in 1..min(height - 1 - c.x, c.y)) {
            findSquareAt(c, i, Quadrant.III);
        }
    }

    fun countSquares(): Int = treeCache.values.sumOf {
        it.values.count {
            it != null
        }
    }
}

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 3

    private fun TInput.parse(): Forest = Forest(map {
        it
            .toCharList()
            .map(Tile::parse)
    })


    @Solved("281")
    override fun part1(input: TInput): Any? {
        val grid = input.parse()
        grid.forEachWithCoord { coord, tile ->
            if (tile == Tile.Tree) {
                cacheSquaresAt(coord)
            }
        }
        return grid.countSquares()
    }

    override fun part2(input: TInput): Any? {
        return ""
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}