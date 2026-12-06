package zip.sadan.util.collections.graph

class SquareUndirectedGraph<T> : UndirectedGraph<T>() {
    fun corners(): List<Node<T>> {
        val corners = nodes.filter {
            it.relatedEdges.size == 2
        };
        check(corners.size == 4) {
            "not a square"
        }
        return corners;
    }
}