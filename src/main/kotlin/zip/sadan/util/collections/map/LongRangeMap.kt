package zip.sadan.util.collections.map

open class LongRangeMap<V> : RangeMap<Long, V>() {
    override fun prevKey(key: Long): Long = key - 1;

    override fun nextKey(key: Long): Long = key + 1;

    operator fun set(rng: LongRange, v: V) {
        this[rng as OpenEndRange<Long>] = v
    }
}