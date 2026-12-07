package zip.sadan.util.collections.graph

import java.util.Objects

abstract class Edge<N>(val from: Node<N>, val to: Node<N>) {
    var weight: Double = 1.0;

    override fun toString(): String = if (isDirected()) {
        "DirectedEdge($from->$to)"
    } else {
        "Edge($from<->$to)"
    }

    fun isLoop(): Boolean = from === to;

    abstract fun isDirected(): Boolean;

    abstract override fun equals(other: Any?): Boolean
    abstract override fun hashCode(): Int;
}