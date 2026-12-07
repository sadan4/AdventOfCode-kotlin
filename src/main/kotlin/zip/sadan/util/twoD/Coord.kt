package zip.sadan.util.twoD

import zip.sadan.util.direction.Diagonal
import zip.sadan.util.direction.IHasShift
import zip.sadan.util.direction.Linear
import zip.sadan.util.direction.Quadrant
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sign


class Coord(val x: Int, val y: Int) {

    constructor(a: Int) : this(a, a)
    constructor(a: Pair<Int, Int>) : this(a.first, a.second)

    fun pack(): Long {
        val x = x.toLong()
        return (x shl 32) or (y.toLong() and 0xFFFFFFFFL)
    }

    companion object {
        fun unpack(packed: Long): Coord {
            return Coord((packed ushr 32).toInt(), (packed and 0xFFFFFFFFL).toInt())
        }

        val ZERO = Coord(0, 0)

        /**
         * normalize [tr] and [bl] so that [Pair.first] is the top left and [Pair.second] is the bottom right
         */
        tailrec fun normalizeForRect(tr: Coord, bl: Coord): Pair<Coord, Coord> {
            // normalize so `this` is top right and `bl` is bottom left
            if (tr.x > bl.x) {
                val ntr = Coord(bl.x, tr.y);
                val nbl = Coord(tr.x, bl.y);
                return normalizeForRect(ntr, nbl)
            }
            if (tr.y > bl.y) {
                val ntr = Coord(tr.x, bl.y);
                val nbl = Coord(bl.x, tr.y);
                return normalizeForRect(ntr, nbl);
            }
            return Pair(tr, bl);
        }

        private fun closestButNotZero(ox: Int, oy: Int): Int =
            if (ox == 0 || oy == 0) abs(ox + oy) else Math.min(abs(ox), abs(oy))

        public operator fun Int.times(other: Coord): Coord = other * this;

        public operator fun Int.plus(other: Coord): Coord = other + this

        public operator fun Int.minus(other: Coord): Coord {
            return Coord(this - other.x, this - other.y);
        }
    }

    operator fun component1(): Int = x
    operator fun component2(): Int = y

    fun manhattanDistanceTo(other: Coord): Int = abs(x - other.x) + abs(y - other.y)

    fun withManhattanRadius(r: Int): Sequence<Coord> = sequence {
        require(r >= 0) { "negative radius" };
        val (x, y) = this@Coord;
        if (r == 0) {
            yield(this@Coord);
        }
        for (i in 0 until r) {
            val j = r - i;
            yield(Coord(x + i, y + j)) // NE
            yield(Coord(x + j, y - i)) // SE
            yield(Coord(x - i, y - j)) // SW
            yield(Coord(x - j, y + i)) // NW
        }

    }

    fun linearNeighborsWithDir(): List<Pair<Linear, Coord>> {
        return listOf(
            Linear.N to this + Linear.N,
            Linear.S to this + Linear.S,
            Linear.E to this + Linear.E,
            Linear.W to this + Linear.W,
        )
    }

    fun linearNeighbors(): List<Coord> = this
        .linearNeighborsWithDir()
        .map {
            it.second
        }

    fun diagonalNeighbors(): List<Coord> {
        return listOf(
            this + Diagonal.NE,
            this + Diagonal.NW,
            this + Diagonal.SE,
            this + Diagonal.SW,
        )
    }

    fun neighbors(): List<Coord> = linearNeighbors() + diagonalNeighbors()

    fun toPair(): Pair<Int, Int> = Pair(x, y)

    fun getQuadrant(): Quadrant {
        return when {
            x > 0 && y > 0 -> Quadrant.I
            x < 0 && y > 0 -> Quadrant.II
            x < 0 && y < 0 -> Quadrant.III
            x > 0 && y < 0 -> Quadrant.IV
            else -> throw IllegalArgumentException("x or y must be non-zero")
        }
    }

    override fun toString(): String {
        return "($x, $y)"
    }

    operator fun plus(other: Coord): Coord {
        return Coord(x + other.x, y + other.y)
    }

    operator fun minus(other: Coord): Coord {
        return Coord(x - other.x, y - other.y)
    }

    operator fun plus(other: IHasShift): Coord {
        return this + other.toShift();
    }

    operator fun minus(other: IHasShift): Coord {
        return this - other.toShift();
    }

    operator fun plus(other: Int): Coord {
        return Coord(x + other, y + other)
    }

    operator fun minus(other: Int): Coord {
        return Coord(x - other, y - other)
    }

    operator fun times(other: Coord): Coord {
        return Coord(x * other.x, y * other.y)
    }

    operator fun times(other: Int): Coord {
        return Coord(x * other, y * other)
    }

    operator fun div(other: Int): Coord {
        return Coord(x / other, y / other)
    }

    operator fun unaryMinus(): Coord {
        return Coord(-x, -y)
    }

    private fun canGoTo(other: Coord): Boolean {
        val (ox, oy) = other
        if ((ox - x) * (oy - y) == 0) return true
        if (ox == 0 || oy == 0) return true
        return abs(ox / oy) == abs(x / y)
    }

    infix fun lineTo(other: Coord): CIterator {
        if (!canGoTo(other)) {
            throw IllegalArgumentException("with lineTo, the other coord must be reachable with intervals of 1 from this coord")
        }
        val (ox, oy) = this - other
        if (ox == 0 && oy == 0) return CoordIterator.empty
        val t = closestButNotZero(ox, oy)
        val dx = -ox.sign
        val dy = -oy.sign
        return object : CIterator() {
            private var i = 0
            override fun hasNext(): Boolean = i <= t
            override fun next(): Coord = Coord(x + (i * dx), y + (i++ * dy))
        }
    }

    operator fun rangeTo(other: Coord): CIterator {
        if (!canGoTo(other)) {
            throw IllegalArgumentException("with rangeTo, the other coord must be reachable with intervals of 1 from this coord")
        }
        val (ox, oy) = this - other
        if (ox == 0 && oy == 0) return CoordIterator.empty
        val t = closestButNotZero(ox, oy)
        val dx = -ox.sign
        val dy = -oy.sign
        return object : CIterator() {
            private var i = 0
            override fun hasNext(): Boolean = i <= t
            override fun next(): Coord = Coord(
                if (dx == 0) x else i * dx,
                if (dy == 0) {
                    i++;
                    y
                } else i++ * dy
            )
        }
    }

    operator fun rangeUntil(other: Coord): CIterator {
        if (!canGoTo(other)) {
            throw IllegalArgumentException("with rangeUntil, the other coord must be reachable with intervals of 1 from this coord")
        }
        val (ox, oy) = this - other
        if (ox == 0 && oy == 0) return CoordIterator.empty
        val t = closestButNotZero(ox, oy)
        val dx = -ox.sign
        val dy = -oy.sign
        return object : CIterator() {
            private var i = 0
            override fun hasNext(): Boolean = i < t
            override fun next(): Coord = Coord(i * dx, i++ * dy)
        }
    }

    /**
     * returns an iterable of all the coords bewteen this one, assuming they made a 2d window
     */
    infix fun to(bl: Coord): CIterator {
        val (ox, oy) = bl
        val count = with(this) {
            val size = this - bl;
            size.x.toLong() * size.y.toLong();
        }
        return object : CIterator() {
            override fun count(): Long = count;
            private var i = x;
            private var j = y;
            override fun hasNext(): Boolean = i <= ox && j <= oy

            override fun next(): Coord = if (j == oy) {
                j = y
                Coord(i++, oy)
            } else {
                Coord(i, j++)
            }
        }
    }

    fun distanceTo(other: Coord): Double = hypot((x - other.x).toDouble(), (y - other.y).toDouble())

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Coord

        if (x != other.x) return false
        if (y != other.y) return false

        return true
    }

    override fun hashCode(): Int {
        var result = x
        result = 31 * result + y
        return result
    }
}

typealias MGrid<T> = MutableList<MutableList<T>>

operator fun <T> List<List<T>>.get(c: Coord): T = this[c.y][c.x]
operator fun <T> MGrid<T>.set(c: Coord, value: T): T = this[c.y].set(c.x, value)