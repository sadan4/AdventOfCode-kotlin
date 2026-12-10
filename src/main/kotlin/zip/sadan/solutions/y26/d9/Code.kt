package zip.sadan.solutions.y26.d9

import zip.sadan.Solution
import zip.sadan.solutions.y26.d9.Tile.Trace.F
import zip.sadan.solutions.y26.d9.Tile.Trace.Horizontal
import zip.sadan.solutions.y26.d9.Tile.Trace.J
import zip.sadan.solutions.y26.d9.Tile.Trace.L
import zip.sadan.solutions.y26.d9.Tile.Trace.Vertical
import zip.sadan.solutions.y26.d9.Tile.Trace._7
import zip.sadan.util.collections.list.toCharList
import zip.sadan.util.debug.Solved
import zip.sadan.util.direction.Linear
import zip.sadan.util.input.UseFile
import zip.sadan.util.twoD.Coord
import zip.sadan.util.twoD.RectangularGrid
import zip.sadan.util.twoD.RectangularGrid.Companion.forEachWithCoord
import kotlin.collections.map

private typealias TInput = List<String>

private sealed interface Tile {
    data object Obstruction : Tile {
        override fun toString(): String = "▓"
    }

    data object Damaged : Tile {
        override fun toString() = "."
    }

    abstract override fun toString(): String;

    enum class Trace : Tile {
        Vertical, Horizontal,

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
        J;

        override fun toString(): String = when (this) {
            Vertical -> "┃"
            Horizontal -> "━"
            F -> "┏"
            _7 -> "┓"
            L -> "┗"
            J -> "┛"
        }

        fun baseTime(): Long = when (this) {
            Vertical -> 2
            Horizontal -> 3
            F -> 5
            _7 -> 7
            L -> 11
            J -> 13
        }

        fun relatedDirs(): List<Linear> = when (this) {
            Vertical -> Vertical_related

            Horizontal -> Horizontal_related

            F -> F_related
            _7 -> _7_related
            L -> L_related
            J -> J_related
        }

        companion object {
            val Vertical_related = listOf(Linear.N, Linear.S);

            val Horizontal_related = listOf(Linear.E, Linear.W);

            val F_related = listOf(Linear.S.compliment(), Linear.E);
            val _7_related = listOf(Linear.S.compliment(), Linear.W)
            val L_related = listOf(Linear.N.compliment(), Linear.E);
            val J_related = listOf(Linear.N.compliment(), Linear.W);
            fun forDirs(dirs: Collection<Linear>): Trace? {
                if (dirs.size != 2) {
                    return null;
                }
                for (t in Trace.entries) {
                    if (t
                            .relatedDirs()
                            .all(dirs::contains)
                    ) {
                        return t
                    }
                }
                return null
            }
        }
    }

    companion object {
        fun parse(c: Char): Tile = when (c) {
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

private class Board(t: List<List<Tile>>) : RectangularGrid<Tile>(t) {
    init {
        spaceOutput = false
    }

    private fun Coord.denseIndex(): Int = y * width + x

    private val networkBuffer = ArrayList<Coord>();
    fun isOneNetwork(new: Coord, old: Coord): Boolean {
        val seen = BooleanArray(width * height);
        seen[new.denseIndex()] = true;
        seen[old.denseIndex()] = true;
        val stack = networkBuffer;
        stack.add(new);
        var foundStart = false;
        var nd = 0;
        while (stack.isNotEmpty()) {
            val c = stack.removeLast();
            var cIsDamaged = false;
            var cDirs = emptyList<Linear>();
            val cv = this[c];
            if (cv === Tile.Damaged) {
                cIsDamaged = true;
                ++nd;
            } else {
                cDirs = (cv as Tile.Trace).relatedDirs();
            }
            if (c == Coord.ZERO) {
                foundStart = true;
                continue;
            }
            for (d in Linear.entries) {
                val c2 = c + d;
                if (c2 !in this || seen[c2.denseIndex()]) {
                    continue;
                }
                if ((cIsDamaged || cDirs[0] === d || cDirs[1] === d) && canConnect(c2, d.compliment())) {
                    seen[c2.denseIndex()] = true;
                    stack += c2;
                }
            }
        }
        stack.clear();
        return foundStart && nd == count(Tile.Damaged)
    }

    fun canConnect(c: Coord, inDir: Linear): Boolean = if (this[c] === Tile.Damaged) true else canAcceptFrom(c, inDir)

    fun canAcceptFrom(c: Coord, inDir: Linear): Boolean {
        return (this[c] as? Tile.Trace)
            ?.relatedDirs()
            ?.contains(inDir) ?: false
    }

    fun score(): Long = allCoords().sumOf {
        val v = this[it];
        if (v is Tile.Trace) {
            val coeff = 1 + it.x * 1000 + it.y;
            coeff * v.baseTime()
        } else {
            0
        }
    }
}

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 9

    private fun TInput.parse() = Board(map {
        it
            .toCharList()
            .map(Tile::parse)
    })

    @Solved("8027335701")
    override fun part1(input: TInput): Any? {
        val g = input.parse();
        while (true) {
            var didChange = false;
            // TODO: linked hashset faster if we keep it over multiple iterations?
            g.forEachWithCoord { coord, trace ->
                if (this[coord] != Tile.Damaged) {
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
                        g.canAcceptFrom(coord, dir.compliment()) || g[coord] == Tile.Damaged
                    }
                    .map {
                        it.first
                    }
                if (wantConnection.size == 2) {
                    Tile.Trace
                        .forDirs(wantConnection)
                        ?.let {
                            if (g[coord] != it) {
                                didChange = true
                                g[coord] = it
                            }
                        }
                } else if (couldConnect.size == 2) {
                    Tile.Trace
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

    @Solved("8736555205")
    override fun part2(input: TInput): Any? {
        val g = input.parse();
        while (true) {
            var didChange = false;
            // TODO: linked hashset faster if we keep it over multiple iterations?
            g.forEachWithCoord { coord, trace ->
                if (this[coord] !is Tile.Damaged) {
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
                        g.canAcceptFrom(coord, dir.compliment()) || g[coord] is Tile.Damaged
                    }
                    .map {
                        it.first
                    }
                if (wantConnection.size == 2) {
                    Tile.Trace
                        .forDirs(wantConnection)
                        ?.let {
                            if (g[coord] != it) {
                                didChange = true
                                g[coord] = it
                            }
                        }
                } else if (couldConnect.size == 2) {
                    Tile.Trace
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
        check(g[Coord.ZERO] == Tile.Trace.F) {
            "top left is not ${Tile.Trace.F}"
        }
        tailrec fun solveBacktracking(cur: Coord, comingFrom: Linear, depth: Int): Boolean {
            // starting point
            if (cur == Coord.ZERO) {
                return g.all { it !is Tile.Damaged };
            }
            val v = g[cur];
            return if (v is Tile.Trace) {
                val moveTo = v
                    .relatedDirs()
                    .first {
                        it != comingFrom
                    };
                solveBacktracking(cur + moveTo, moveTo.compliment(), depth + 1);
            } else {
                var nextWillBeTile = false;
                for (d in Linear.entries) {
                    val c = cur + d;
                    if (d != comingFrom && c in g && g.canAcceptFrom(c, d.compliment())) {
                        nextWillBeTile = true;
                        break;
                    }
                }
                outer@ for (d in Linear.entries) {
                    val c = cur + d;
                    if (!(d != comingFrom && c in g && ((!nextWillBeTile && g[c] === Tile.Damaged) || g.canAcceptFrom(
                            c,
                            d.compliment()
                        )))
                    ) {
                        continue;
                    }
                    val newCTile = Tile.Trace.forDirs(listOf(comingFrom, d))!!;
                    g[cur] = newCTile;
                    for (d2 in Linear.entries) {
                        val c2 = cur + d2;
                        if (c2 !in g) {
                            continue;
                        }
                        val v2 = g[c2];
                        if (v2 !== Tile.Damaged) {
                            continue;
                        }
                        var c = 0;
                        for (d3 in Linear.entries) {
                            val c3 = c2 + d3;
                            if (c3 !in g) {
                                continue;
                            }
                            if (!g.canAcceptFrom(c3, d3.compliment()) && g[c3] !== Tile.Damaged) {
                                continue
                            }
                            ++c;
                        }
                        if (c < 2) {
                            g[cur] = Tile.Damaged;
                            continue@outer
                        }
                    }
                    if (c != Coord.ZERO && !g.isOneNetwork(c, cur)) {
                        g[cur] = Tile.Damaged;
                        continue@outer;
                    }
                    @Suppress("NON_TAIL_RECURSIVE_CALL")
                    if (solveBacktracking(c, d.compliment(), depth + 1)) {
                        return true
                    }
                    g[cur] = Tile.Damaged;
                }
                false
            }
        }

        fun start(): Boolean {
            val cur = Coord.ZERO;
            val comingFrom = Linear.S
            val v = g[cur];
            check(v !is Tile.Obstruction) {
                "can't move to obstruciton"
            }
            val backDir = comingFrom.compliment()
            return if (v is Tile.Trace) {
                val moveTo = v
                    .relatedDirs()
                    .first {
                        it != backDir
                    }
                solveBacktracking(cur + moveTo, moveTo.compliment(), 0);
            } else {
                val candidates = cur
                    .linearNeighborsWithDir()
                    .filter { [d, c] ->
                        d != backDir && c in g && g.canAcceptFrom(c, d.compliment())
                    }
                for ([d, c] in candidates) {
                    val newCTile = Tile.Trace.forDirs(listOf(backDir, d))!!;
                    g[cur] = newCTile;
                    if (solveBacktracking(c, d.compliment(), 0)) {
                        return true
                    }
                    g[cur] = Tile.Damaged;
                }
                false
            }
        }
        check(start());
        return g.score();
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}