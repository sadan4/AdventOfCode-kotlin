package zip.sadan.util.collections.graph

open class UndirectedGraph<N>() : Graph<N>() {
    constructor(nodes: Iterator<N>) : this() {
        for (n in nodes) {
            if (n !in this) {
                addNewNode(n);
            }
        }
    }

    override fun mkEdge(from: Node<N>, to: Node<N>): Edge<N> = UndirectedEdge(from, to);
    override fun toDotRepr(): String {
        val sb = StringBuilder();
        sb.appendLine("strict graph G {");
        for (node in this) {
            if (node.relatedEdges.isNotEmpty()) {
                continue;
            }
            sb.appendLine("\t\"${node.v}\";");
        }
        for (edge in edgeIterator()) {
            sb.appendLine("\t\"${edge.from.v}\" -- \"${edge.to.v}\";");
        }
        sb.append("}");
        return sb.toString();
    }

    override fun onMutate() {
        distanceCache.clear()
    }

    private val distanceCache = HashMap<UndirectedEdge<N>, Int>();

    fun distanceBetween(from: Node<N>, to: Node<N>): Int {
        return distanceCache.getOrPut(UndirectedEdge(from, to)) {
            bfs(from) { node, depth ->
                if (node === to) {
                    depth
                } else {
                    null
                }
            }!!
        }
    }
}