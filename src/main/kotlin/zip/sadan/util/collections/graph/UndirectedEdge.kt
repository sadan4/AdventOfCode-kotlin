package zip.sadan.util.collections.graph

/**
 * a connection between two nodes where the order does not matter `UndirectedEdge(a, b) == UndirectedEdge(b, a)`
 */
class UndirectedEdge<N>(a: Node<N>, b: Node<N>) : Edge<N>(a, b) {
    override fun isDirected(): Boolean = false

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as UndirectedEdge<*>
        return (from == other.from && to == other.to) ||
            (from == other.to && to == other.from)
    }

    override fun hashCode(): Int {
        val a = from.hashCode()
        val b = to.hashCode()
        return (a + b) * 31 + (a * b)
    }
}