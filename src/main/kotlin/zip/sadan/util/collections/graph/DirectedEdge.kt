package zip.sadan.util.collections.graph

import java.util.Objects

/**
 * an [Edge] where the order of nodes matters
 */
class DirectedEdge<N>(from: Node<N>, to: Node<N>) : Edge<N>(from, to) {
    override fun isDirected(): Boolean = true
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as DirectedEdge<*>

        if (from != other.from) return false
        if (to != other.to) return false

        return true
    }

    override fun hashCode(): Int {
        return Objects.hash(from, to);
    }
}