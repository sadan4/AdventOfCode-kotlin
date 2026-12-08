package zip.sadan.util.collections.set

import zip.sadan.util.collections.map.RangeMap

class RangeSet<K : Comparable<K>>() : RangeMap<K, Unit>() {
    constructor(it: Iterable<OpenEndRange<K>>) : this() {
        it.forEach(::insert)
    }

    fun insert(rng: OpenEndRange<K>) {
        this[rng] = Unit
    }

    operator fun plusAssign(rng: OpenEndRange<K>) {
        insert(rng)
    }

    fun ranges(): Sequence<OpenEndRange<K>> = iterator().map {
        it.first
    }
}