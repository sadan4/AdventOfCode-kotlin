package zip.sadan.util.collections.graph

import java.util.Objects

abstract class Edge<N>(val from: N, val to: N) {
    abstract fun isDirected(): Boolean;

    abstract override fun equals(other: Any?): Boolean

    override fun toString(): String = if (isDirected()) {
        "DirectedEdge($from->$to)"
    } else {
        "Edge($from<->$to)"
    }

    abstract override fun hashCode(): Int;
}