package zip.sadan.solutions.y26.d9

import zip.sadan.Solution
import zip.sadan.util.collections.list.toCharList
import zip.sadan.util.direction.Direction
import zip.sadan.util.twoD.Coord
import zip.sadan.util.twoD.RectangularGrid
import java.io.File

private typealias TInput = List<String>

private enum class Trace {
    Obstruction,
    Damaged,
    Vertical,
    Horizontal,

    /**
     * F connects to the tile below it and the tile to the right.
     */
    F,

    /**
     * 7 connects to the tile below it and the tile to the left.
     */
    _7,

    /**
     * L connects to the tile above it and the tile to the right.
     */
    L,

    /**
     * J connects to the tile above it and the tile to the left.
     */
    J
    ;

    override fun toString(): String = when (this) {
        Obstruction -> "#"
        Damaged -> "."
        Vertical -> "|"
        Horizontal -> "-"
        F -> "F"
        _7 -> "7"
        L -> "L"
        J -> "J"
    }

    companion object {
        fun parse(c: Char): Trace = when (c) {
            '#' -> Obstruction
            '.' -> Damaged
            '|' -> Vertical
            '-' -> Horizontal
            'F' -> F
            '7' -> _7
            'L' -> L
            'J' -> J
            else -> error("invalid char: $c")
        }
    }
}

private class Board(t: List<List<Trace>>) : RectangularGrid<Trace>(t) {
    /**
     * returns true if [c] *can* form a connection to the node in [inDir]
     */
//    fun canConnectTo(c: Coord, inDir: Direction): Boolean {
//        require(inDir == Direction.N || inDir == Direction.E || inDir == Direction.S || inDir == Direction.S) {
//            "invalid dir: $inDir"
//        }
//        if (c + inDir !in this) {
//            return false;
//        }
//    }
//
//    fun canAcceptFrom(c: Coord, inDir: Direction): Boolean = when (this[c]) {
//        Trace.Obstruction -> false
//        Trace.Damaged -> true // ???
//        Trace.Vertical -> inDir == Direction.N || inDir == Direction.S
//        Trace.Horizontal -> inDir == Direction.E || inDir == Direction.W
//        Trace.F -> inDir == Direction.S || inDir == Direction.E
//        Trace._7 -> inDir == Direction.S || inDir == Direction.W
//        Trace.L -> inDir == Direction.N || inDir == Direction.E
//        Trace.J -> inDir == Direction.N || inDir == Direction.W
//    }
}

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 9

    private fun TInput.parse() = Board(map {
        it
            .toCharList()
            .map(Trace::parse)
    })

    override fun part1(input: TInput): Any? {
        val g = input.parse();
        println("width: ${g.width}, height: ${g.height}")
        // iterate over every square.
        // for each square, list neibhors that can connect.
        // if num==2, make connection
        // repeat until nothing has changed
        return ""
    }

    override fun part2(input: TInput): Any? {
        return ""
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}