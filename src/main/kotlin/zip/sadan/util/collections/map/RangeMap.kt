package zip.sadan.util.collections.map

import java.util.TreeMap


open class RangeMap<K, V>
    where K : Comparable<K> {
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

    /**
     * start(inclusive)
     * end(exclusive)
     */
    private val map = TreeMap<K, Marker<V>>();

    fun isEmpty(): Boolean = map.isEmpty();
    fun isNotEmpty(): Boolean = !isEmpty();

    fun clear() {
        map.clear();
    }

    operator fun get(k: K): V? = map.floorEntry(k)?.value?.getOrNull();

    operator fun contains(k: K): Boolean {
        val e = map.floorEntry(k) ?: return false
        // we can't do a null check here because this[k] could equal null
        return !e.value.isMarker
    }

    operator fun set(rng: OpenEndRange<K>, v: V) {
        val s = rng.start;
        val e = rng.endExclusive;
        if (s >= e) return;

        // say the map looks like this
        // [1..<5 -> a]
        // and we are setting 3..<8 to a
        // we extend 1..<5 instead of adding a new starting marker at 3
        val pe = map.lowerEntry(s);
        val shouldMergeWithPrevious = pe != null && !pe.value.isMarker && pe.value.value == v;

        val fe = map.floorEntry(e);
        val endMarker: Marker<V>? = when {
            // say the map looks like this
            // [1..<5]
            // and we are setting 3..<8
            // nothing covers 8, so 3..<8 needs its own ending marker
            fe == null || fe.value.isMarker -> Marker.empty()
            // say the map looks like this
            // [5..<10 -> a]
            // and we are setting 3..<7 to a
            // 7 is already covered by a, so 3..<7 merges into it and we don't need a key at 7
            fe.value.value == v -> null
            // setting 1..<3 to b in a map that already has 1..<10 -> a
            // we need a starting marker for a at 3
            else -> fe.value
        };

        // if we are merging right we also have to delete the starting marker at e
        // [5..<10 -> a], setting 3..<5 to a, we delete 5 so we get 3..<10
        map.subMap(s, true, e, endMarker == null).clear();
        // say the map looks like this
        // [5..<10]
        // and we are inserting something from 3..<5
        // the starting marker for 5..<10 is already our ending marker, so we leave it alone
        if (endMarker != null && fe?.key != e) {
            map[e] = endMarker;
        }
        if (!shouldMergeWithPrevious) {
            map[s] = Marker(v);
        }
    }

    override fun toString(): String {
        val sb = StringBuilder();
        sb.append("RangeMap(");
        sb.append(
            iterator().joinToString { [rng, v] ->
                "$rng -> $v"
            }
        )
        sb.append(")")
        return sb.toString()
    }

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
