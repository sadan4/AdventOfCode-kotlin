package zip.sadan.util.collections.map

open class IntRangeMap<V> : RangeMap<Int, V>() {
    override fun prevKey(key: Int): Int = key - 1;

    override fun nextKey(key: Int): Int = key + 1;

    operator fun set(rng: IntRange, v: V) {
        this[rng as OpenEndRange<Int>] = v
    }
}