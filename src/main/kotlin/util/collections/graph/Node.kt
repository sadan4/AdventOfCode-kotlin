package zip.sadan.util.collections.graph

class Node<N>(val v: N) {
    val relatedEdges = mutableSetOf<Edge<N>>();
    fun outgoingEdges(): List<Edge<N>> = relatedEdges.filter {
        !it.isDirected() || it.from == this
    }

    override fun toString(): String {
        return "Node(v=$v, numEdges=${relatedEdges.size}"
    }
}