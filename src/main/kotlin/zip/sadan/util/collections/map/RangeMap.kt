package zip.sadan.util.collections.map

import java.util.TreeMap

private class Marker<T> private constructor(val isMarker: Boolean, value: T?) {
    private val v: T? = value
    val value: T
        get() {
            check(!isMarker)
            @Suppress("UNCHECKED_CAST") return v as T
        }

    private constructor() : this(true, null)
    constructor(value: T) : this(false, value)

    fun getOrNull(): T? = v

    override fun toString(): String = if (isMarker) "Marker" else "Marker($v)"

    companion object {
        private val INSTANCE: Marker<*> = Marker<Unit>();

        @Suppress("UNCHECKED_CAST")
        fun <T> empty(): Marker<T> = INSTANCE as Marker<T>
    }
}

// FIXME: wrap keys in a type that also contains the bounds so we don't have to be abstract over add and sub operations
abstract class RangeMap<K, V>
    where K : Comparable<K> {
    /**
     * start(inclusive)
     * end(exclusive)
     */
    private val map = TreeMap<K, Marker<V>>();

    fun isEmpty(): Boolean = map.isEmpty();
    fun isNotEmpty(): Boolean = !isEmpty();

    operator fun get(k: K): V? = map.floorEntry(k)?.value?.getOrNull();

    operator fun set(k: ClosedRange<K>, v: V) {
        this[k.start..<nextKey(k.endInclusive)] = v
    }

    operator fun contains(k: K): Boolean {
        val e = map.floorEntry(k) ?: return false
        // we can't do a null check here because this[k] could equal null
        return !e.value.isMarker
    }

    operator fun set(rng: OpenEndRange<K>, v: V) {
        val s = rng.start;
        val e = rng.endExclusive;
        var isEndStartOfOtherRange = false;
        var shouldMergeWithPrevious = false;
        // we don't have to handle if (s in map) (general case)
        // case 1: map[s].isMarker -> end will still be marked by our start value
        // case 2: !map[s].isMarker -> s is the start of a range, we would fully overwrite it, rewriting the end is handled by below
        run {
            val pk = prevKey(s);
            if (pk in this && this[pk] == v) {
                shouldMergeWithPrevious = true;
            }
        }
        if (e in map) {
            val ev = map[e]!!;
            val from = if (!ev.isMarker) {
                // say the map looks like this
                // [5..10]
                // and we are inserting something from 3..<5
                // we will use the starting marker for 5..10 as the ending marker for 3..<5
                // so we shouldn't delete it when making room for this entry
                isEndStartOfOtherRange = true;
                if (ev.value == v) {
                    // merge equal ranges
                    e
                } else {
                    prevKey(e)
                }
            } else {
                // say the map looks like this
                // [5..<10]
                // and we are inserting something from 3..<10
                // we need to also delete the ending marker for 5..10
                e
            }
            val nv = map.higherEntry(e);
            removeAllIn(s..from)
        } else if (e in this && this[e] == v) {
            // if rng is 3..5 and we are inserting into 4..10
            // we still have to clear everything in 3..5
            removeAllIn(s..e)
            isEndStartOfOtherRange = true;
        } else {
            // inserting into an existing range
            val pe = map.lowerEntry(e);
            val ne = map.higherEntry(e);
            var from = e;
            if (pe != null) {
                // setting 1..2 in a map that already has a mapping for 1..10
                if (!pe.value.isMarker) {
                    map[e] = pe.value;
                    from = prevKey(e);
                    isEndStartOfOtherRange = true;
                }
                // setting 4..5 in a map that already has 1..8
                // we don't have to add an ending marker for 1..<4 because the starting marker for 4 handles it
            } else {
                check(ne == null || !ne.value.isMarker) {
                    "first map entry is a marker"
                }
            }
            removeAllIn(s..from);
        }
        if (!shouldMergeWithPrevious) {
            map[s] = Marker(v);
        }
        if (!isEndStartOfOtherRange) {
            map[e] = Marker.empty();
        }
    }

    private fun removeAllIn(rng: ClosedRange<K>) {
        var s = rng.start;
        var e: K? = rng.endInclusive;
        map.remove(s);
        while (e != null && e > s) {
            map.remove(e);
            e = map.lowerKey(e);
        }
    }

    override fun toString(): String {
        val sb = StringBuilder();
        sb.append("RangeMap(");
        sb.append(
            iterator()
                .map { (rng, v) ->
                    "$rng -> $v"
                }
                .joinToString()
        )
        sb.append(")")
        return sb.toString()
    }

    /**
     * return a key strictly before [key] such that no such K exists where  ret < K < [key]
     */
    // TODO: make sure there are tests that excersize this code path at integer limits
    protected abstract fun prevKey(key: K): K;

    /**
     * return a key strictly after [key] such that no such K exists where  [key] < K < ret
     */
    // TODO: make sure there are tests that excersize this code path at integer limits
    protected abstract fun nextKey(key: K): K;

    fun iterator(): Sequence<Pair<OpenEndRange<K>, V>> = sequence {
        val self = this@RangeMap;
        val map = self.map;
        var cur = map.firstEntry();
        while (cur != null && !cur.value.isMarker) {
            val start = cur.key;
            val v = cur.value.value;
            cur = map.higherEntry(start)!!;
            val end = cur.key;
            if (cur.value.isMarker) {
                cur = map.higherEntry(end);
            }
            yield(start..<end to v);
        }
        check(cur == null || map.lastEntry() == cur);
    }
}
