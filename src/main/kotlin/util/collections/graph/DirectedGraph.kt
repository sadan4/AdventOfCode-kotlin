package zip.sadan.util.collections.graph

class DirectedGraph<N> : Graph<N>() {
    override fun mkEdge(from: Node<N>, to: Node<N>): Edge<N> = DirectedEdge(from, to);
}