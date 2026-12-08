package zip.sadan.util.collections.graph

class DirectedGraph<N> : Graph<N>() {
    override fun mkEdge(from: Node<N>, to: Node<N>): Edge<N> = DirectedEdge(from, to);
    override fun toDotRepr(): String {
        val sb = StringBuilder();
        sb.appendLine("strict digraph G {");
        for (node in this) {
            if (node.relatedEdges.isNotEmpty()) {
                continue;
            }
            sb.appendLine("\t\"${node.v}\";");
        }
        for (edge in edgeIterator()) {
            sb.appendLine("\t\"${edge.from.v}\" -> \"${edge.to.v}\";");
        }
        sb.append("}");
        return String(sb);
    }

    fun isAcyclic(): Boolean {
        try {
            topsort()
            return true;
        } catch (e: CycleException) {
            return false;
        }
    }


    /**
     * gets all nodes that do not have outgoing edges
     *
     * Complexity: O(|V|)
     *
     * @returns the graph sink nodes.
     */
    fun sinks() = asSequence()
        .filter {
            it.isSink()
        }

    /**
     * implementation of a [Topological sort](https://en.wikipedia.org/wiki/Topological_sorting)
     *
     * based on [dagre's algorthim](https://github.com/dagrejs/graphlib/blob/master/lib/alg/topsort.ts)
     */
    @Throws(CycleException::class)
    fun topsort(): ArrayList<Node<N>> {
        val visited = HashSet<Node<N>>();
        val stack = HashSet<Node<N>>();
        val results = ArrayList<Node<N>>();

        @Throws(CycleException::class)
        fun visit(node: Node<N>) {
            if (node in stack) {
                throw CycleException()
            }
            if (node !in visited) {
                stack.add(node)
                visited.add(node)
                node
                    .parents()
                    .forEach(::visit)
                stack.remove(node);
                results.add(node);
            }
        }

        sinks().forEach(::visit)

        if (visited.size != this.size) {
            throw CycleException();
        }

        return results;
    }

    fun sources() = filter {
        it.isSource()
    }

    fun numUniquePathsBetween(start: N, end: N): Long = numUniquePathsBetween(this[start]!!, this[end]!!);
    fun numUniquePathsBetween(start: Node<N>, end: Node<N>): Long = numUniquePathsBetween(start) {
        it == end
    }

    fun numUniquePathsBetween(start: N, isEnd: (Node<N>) -> Boolean): Long =
        numUniquePathsBetween(this[start]!!, isEnd);

    /**
     * paths stop at the first node matching [isEnd]
     */
    fun numUniquePathsBetween(start: Node<N>, isEnd: (Node<N>) -> Boolean): Long {
        var count = 0L;
        val cache = HashMap<Node<N>, Long>();
        fun dfs(stack: HashSet<Node<N>>, parent: Node<N>) {
            val b4 = count;
            for (node in parent.children()) {
                if (stack.contains(node)) {
                    continue;
                }
                if (node in cache) {
                    count += cache[node]!!
                    continue;
                }
                if (isEnd(node)) {
                    ++count;
                } else {
                    stack.add(node);
                    dfs(stack, node);
                    stack.remove(node);
                }
            }
            cache[parent] = count - b4;
        }
        if (isEnd(start)) {
            return 1;
        }
        dfs(hashSetOf(start), start)
        return count;
    }

}