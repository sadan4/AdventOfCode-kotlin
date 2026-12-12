package zip.sadan.util.math

import kotlin.math.max
import kotlin.math.min

value class Interval(override val start: Long, val end: Long) : OpenEndRange<Long> {
    constructor(rng: LongRange) : this(rng.start, rng.endInclusive) {

    }

    fun asRange(): LongRange = start..end

    override fun isEmpty(): Boolean = start > end


    operator fun plus(other: Long): Interval = Interval(start + other, end + other);
    operator fun minus(other: Long): Interval = Interval(start - other, end - other);

    override val endExclusive: Long
        get() {
            check(end != Long.MAX_VALUE);
            return end + 1;
        }

    companion object {
        operator fun Long.plus(iv: Interval) = Interval(this + iv.start, this + iv.end);
        operator fun Long.minus(iv: Interval) = Interval(this - iv.start, this - iv.end);
        private val OpenEndRange<Long>.endInclusive: Long
            get() = if (this is Interval) end else endExclusive - 1

        infix fun OpenEndRange<Long>.intersect(other: OpenEndRange<Long>): Interval =
            Interval(max(start, other.start), min(endInclusive, other.endInclusive))
    }
}