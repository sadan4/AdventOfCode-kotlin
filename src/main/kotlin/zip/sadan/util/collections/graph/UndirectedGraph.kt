package zip.sadan.util.collections.graph

/**
 * a [Graph] where edges go both ways
 *
 * SEE: [DirectedGraph]
 */
open class UndirectedGraph<N>() : Graph<N>() {
    /** Adds each distinct value from [nodes] as an unconnected node. */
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

    /**
     * bfs depth count from [goal] to every node. indexed by [Node.idx].
     * unreachable nodes get -1.
     */
    fun makeDistMap(goal: Node<N>): IntArray {
        val relMap = ensureIndexed();
        val size = this.size;
        val dist = IntArray(size);
        dist.fill(-1);
        val queue = IntArray(size);
        var head = 0;
        var tail = 0;
        val si = goal.idx;
        dist[si] = 0;
        queue[tail++] = si;
        while (head != tail) {
            val n = queue[head++];
            val nd = dist[n] + 1;
            for (c in relMap[n]) {
                if (dist[c] != -1) {
                    continue
                }
                dist[c] = nd
                queue[tail++] = c;
            }
        }
        return dist;
    }
}