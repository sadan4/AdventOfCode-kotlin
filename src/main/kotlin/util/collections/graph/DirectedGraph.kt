package zip.sadan.util.collections.graph

class DirectedGraph<N> : Graph<N>() {
    override fun mkEdge(from: N, to: N): DirectedEdge<N> = DirectedEdge(from, to);
}