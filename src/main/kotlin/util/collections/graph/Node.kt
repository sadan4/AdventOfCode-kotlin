package zip.sadan.util.collections.graph

class Node<N>(val node: N) {
    val relatedEdges = mutableSetOf<Edge<N>>();
}