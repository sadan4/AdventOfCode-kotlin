package zip.sadan.solutions.y26.d9

import zip.sadan.Solution
import zip.sadan.util.collections.list.toCharList
import zip.sadan.util.debug.Solved
import zip.sadan.util.direction.Linear
import zip.sadan.util.input.UseFile
import zip.sadan.util.input.makeLines
import zip.sadan.util.twoD.Coord
import zip.sadan.util.twoD.RectangularGrid
import zip.sadan.util.twoD.RectangularGrid.Companion.forEachWithCoord
import kotlin.collections.map

private typealias TInput = List<String>

private enum class Trace {
    Obstruction,
    Damaged,
    Vertical,
    Horizontal,

    /**
     * ┏
     */
    F,

    /**
     * ┓
     */
    _7,

    /**
     * ┗
     */
    L,

    /**
     * ┛
     */
    J
    ;

    override fun toString(): String = when (this) {
        Obstruction -> "▓"
        Damaged -> "."
        Vertical -> "┃"
        Horizontal -> "━"
        F -> "┏"
        _7 -> "┓"
        L -> "┗"
        J -> "┛"
    }

    fun baseTime(): Long = when (this) {
        Obstruction -> 0
        Damaged -> 0
        Vertical -> 2
        Horizontal -> 3
        F -> 5
        _7 -> 7
        L -> 11
        J -> 13
    }

    fun relatedDirs(): Array<Linear>? = when (this) {
        Obstruction -> null
        Damaged -> null
        Vertical -> arrayOf(Linear.N, Linear.S)

        Horizontal -> arrayOf(Linear.E, Linear.W)

        F -> arrayOf(Linear.S.compliment(), Linear.E)
        _7 -> arrayOf(Linear.S.compliment(), Linear.W)
        L -> arrayOf(Linear.N.compliment(), Linear.E)
        J -> arrayOf(Linear.N.compliment(), Linear.W)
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

        val connectingTraces = arrayOf(Vertical, Horizontal, F, _7, L, J);

        fun forDirs(dirs: Collection<Linear>): Trace? {
            if (dirs.size != 2) {
                return null;
            }
            for (t in connectingTraces) {
                if (t
                        .relatedDirs()!!
                        .all(dirs::contains)
                ) {
                    return t
                }
            }
            return null
        }
    }
}

private class Board(t: List<List<Trace>>) : RectangularGrid<Trace>(t) {
    init {
        spaceOutput = false
    }

    fun canAcceptFrom(c: Coord, inDir: Linear): Boolean = this[c]
        .relatedDirs()
        ?.contains(inDir) ?: false

    fun score(): Long = allCoords().sumOf {
        val coeff = 1 + it.x * 1000 + it.y;
        coeff * this[it].baseTime()
    }
}

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 9

    private fun TInput.parse() = Board(map {
        it
            .toCharList()
            .map(Trace::parse)
    })

    @Solved("8027335701")
    override fun part1(input: TInput): Any? {
        val g = input.parse();
        while (true) {
            var didChange = false;
            // TODO: linked hashset faster if we keep it over multiple iterations?
            g.forEachWithCoord { coord, trace ->
                if (this[coord] != Trace.Damaged) {
                    return@forEachWithCoord
                }
                // nehbigous that want connections
                val wantConnection = coord
                    .linearNeighborsWithDir()
                    .filter { [_, coord] ->
                        coord in g
                    }
                    .filter { [dir, coord] ->
                        g.canAcceptFrom(coord, dir.compliment())
                    }
                    .map {
                        it.first
                    }
                val couldConnect = coord
                    .linearNeighborsWithDir()
                    .filter { [_, coord] ->
                        coord in g
                    }
                    .filter { [dir, coord] ->
                        g.canAcceptFrom(coord, dir.compliment()) || g[coord] == Trace.Damaged
                    }
                    .map {
                        it.first
                    }
                if (wantConnection.size == 2) {
                    Trace
                        .forDirs(wantConnection)
                        ?.let {
                            if (g[coord] != it) {
                                didChange = true
                                g[coord] = it
                            }
                        }
                } else if (couldConnect.size == 2) {
                    Trace
                        .forDirs(couldConnect)
                        ?.let {
                            if (g[coord] != it) {
                                didChange = true
                                g[coord] = it
                            }
                        }
                }
            }
            if (!didChange) {
                break;
            }
        }
        return g.score()
    }

    override fun part2(input: TInput): Any? {
        return ""
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}