package zip.sadan.util.twoD


public typealias CIterator = CoordIterator<Coord>

private fun <T> genericCount(it: Iterable<T>): Long {
    var i = 0L;
    for (_it in it) {
        ++i;
        if (i < 0) {
            error("collection count overflow")
        }
    }
    return i
}

abstract class CoordIterator<in T>() : Iterator<@UnsafeVariance T>, Iterable<@UnsafeVariance T> {
    companion object {
        val empty: CoordIterator<Any> = object : CoordIterator<Any>() {
            override fun hasNext() = false
            override fun next() = throw NoSuchElementException()
        }
    }

    fun isEmpty(): Boolean = !this.hasNext()
    fun isNotEmpty(): Boolean = !isEmpty()
    abstract override fun hasNext(): Boolean

    abstract override fun next(): @UnsafeVariance T

    override fun iterator(): Iterator<@UnsafeVariance T> = this
    open fun count(): Long = genericCount(this);
}