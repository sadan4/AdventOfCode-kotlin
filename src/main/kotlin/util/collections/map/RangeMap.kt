package zip.sadan.util.collections.map

class RangeMap<K : Comparable<K>, V>: MutableCollection<Pair<RangeMap.Range<K>, V>> {
    data class Range<K : Comparable<K>>(override val start: K, override val endInclusive: K) : ClosedRange<K> {
        constructor(rng: ClosedRange<K>) : this(rng.start, rng.endInclusive)
    }

    override fun clear() {
        TODO("Not yet implemented")
    }

    override fun isEmpty(): Boolean {
        TODO("Not yet implemented")
    }

    operator fun get(key: K): V? {
        TODO("Not yet implemented")
    }

    fun getKeyValue(key: K): Pair<K, V>? {
        TODO("Not yet implemented")
    }

    operator fun contains(key: K): Boolean {
        TODO("Not yet implemented")
    }

    fun gaps(): Iterator<Range<K>> {
        TODO("Not yet implemented")
    }

    fun overlapping(r: ClosedRange<K>): Iterator<Pair<Range<K>, V>> {
        TODO("Not yet implemented")
    }

    fun overlaps(r: ClosedRange<K>): Boolean {
        TODO("Not yet implemented")
    }

    fun firstRangeValue(): Pair<Range<K>, V>? {
        TODO("Not yet implemented")
    }

    fun lastRangeValue(): Pair<Range<K>, V>? {
        TODO("Not yet implemented")
    }

    operator fun set(key: Range<K>, value: V) {
        TODO("Not yet implemented")
    }
}