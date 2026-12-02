package zip.sadan.util.collections.iterator

inline fun <T, R> Iterable<T>.lazilyMap(crossinline fn: (T) -> R): Iterator<R> {
    val old = this.iterator()
    return object : Iterator<R> {
        override fun hasNext(): Boolean = old.hasNext()
        override fun next(): R = fn(old.next())
    }
}