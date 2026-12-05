package zip.sadan.util.collections.set

import zip.sadan.util.collections.map.LongRangeMap

class LongRangeSet() : LongRangeMap<Unit>() {
    constructor(it: Iterator<OpenEndRange<Long>>) : this() {
        for (i in it) {
            this.insert(i);
        }
    }

    fun insert(rng: ClosedRange<Long>) {
        this[rng] = Unit
    }

    fun insert(rng: OpenEndRange<Long>) {
        this[rng] = Unit
    }

    fun ranges(): Sequence<LongRange> = iterator().map {
        LongRange(start = it.first.start, endInclusive = it.first.endExclusive - 1)
    }
}