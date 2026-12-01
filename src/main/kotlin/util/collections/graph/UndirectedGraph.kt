package zip.sadan.util.collections.graph

class UndirectedGraph<N> : Graph<N>() {
    override fun mkEdge(from: Node<N>, to: Node<N>): Edge<N> = UndirectedEdge(from, to);
}