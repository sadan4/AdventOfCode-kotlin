package util.collections.map

interface RangeMap<K: Comparable<K>, V> {
    fun get(key: K): V?;

    fun Entry
}