package zip.sadan.util.collections.set

import zip.sadan.util.collections.map.IntRangeMap

class IntRangeSet : IntRangeMap<Unit>() {
    fun insert(rng: ClosedRange<Int>) {
        this[rng] = Unit
    }

    fun insert(rng: OpenEndRange<Int>) {
        this[rng] = Unit
    }

    fun ranges(): Sequence<IntRange> = iterator().map {
        IntRange(start = it.first.start, endInclusive = it.first.endExclusive - 1)
    }
}