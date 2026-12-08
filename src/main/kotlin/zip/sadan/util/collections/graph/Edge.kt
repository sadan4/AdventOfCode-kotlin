package zip.sadan.util.collections.graph

import java.util.Objects

/**
 * a connection between two nodes
 */
sealed class Edge<N>(val from: Node<N>, val to: Node<N>) {
    /**
     * the weight of this edge. defaults to 1.0
     */
    var weight: Double = 1.0
        /**
         * must be set before it's added to the set
         */
        internal set

    override fun toString(): String = if (isDirected()) {
        "DirectedEdge($from->$to)"
    } else {
        "Edge($from<->$to)"
    }

    /**
     * is this edge self-referential: eg a -> a
     */
    fun isLoop(): Boolean = from === to;

    /**
     * true if the order of [from] and [to] matter
     */
    abstract fun isDirected(): Boolean;

    abstract override fun equals(other: Any?): Boolean
    abstract override fun hashCode(): Int;
}