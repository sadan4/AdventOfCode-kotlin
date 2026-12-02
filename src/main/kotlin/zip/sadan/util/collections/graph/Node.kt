package zip.sadan.util.collections.graph

class Node<N>(val v: N) {
    val relatedEdges = mutableSetOf<Edge<N>>();
    fun outgoingEdges(): List<Edge<N>> = relatedEdges.filter {
        !it.isDirected() || it.from == this
    }

    fun relatedNodes(): Sequence<Node<N>> = relatedEdges
        .asSequence()
        .mapNotNull {
            if (it.isLoop()) {
                null
            } else if (it.from == this) {
                it.to
            } else {
                it.from
            }
        }

    override fun toString(): String {
        return "Node(v=$v, numEdges=${relatedEdges.size}"
    }

    override fun hashCode(): Int {
        var result = v.hashCode()
        // we can't hash the edges themselves here because then we would recurse, so use the default hash code impl
        result = 31 * result + System.identityHashCode(relatedEdges)
        return result
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Node<*>

        if (v != other.v) return false
        if (relatedEdges != other.relatedEdges) return false

        return true
    }
}