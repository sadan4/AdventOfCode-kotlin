package zip.sadan.util.collections.graph

class UndirectedGraph<N> : Graph<N>() {
    override fun mkEdge(from: N, to: N): UndirectedEdge<N> = UndirectedEdge(from, to);
}