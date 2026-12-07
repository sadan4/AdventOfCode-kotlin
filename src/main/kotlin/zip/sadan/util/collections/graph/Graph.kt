package zip.sadan.util.collections.graph

abstract class Graph<N> : Collection<Node<N>> {
    protected val nodes = mutableSetOf<Node<N>>();
    protected val edges = mutableSetOf<Edge<N>>();
    protected val nodeMap = mutableMapOf<N, Node<N>>();

    @PublishedApi
    internal var indexedNodes: Array<Node<N>>? = null
        private set

    @PublishedApi
    internal var relatedEdgeMap: Array<IntArray>? = null
        private set

    @PublishedApi
    internal fun ensureIndexed(): Array<IntArray> {
        relatedEdgeMap?.let {
            return it
        }
        val nodeMap = nodes.toTypedArray();
        for (i in nodeMap.indices) {
            nodeMap[i].idx = i
        }
        val related = Array(nodeMap.size) { idx ->
            nodeMap[idx]
                .relatedNodes()
                .map { it.idx }
                .toList()
                .toIntArray()
        }
        indexedNodes = nodeMap
        relatedEdgeMap = related
        return related
    }

    @PublishedApi
    internal fun indexOf(node: Node<N>): Int {
        ensureIndexed()
        val i = node.idx;
        require(indexedNodes!![i] === node) {
            "not in this graph"
        }
        return i
    }

    fun connect(from: N, to: N) = connect(from, to, 1.0)
    fun connect(from: N, to: N, weight: Double) {
        if (!(from in this && to in this)) {
            throw IllegalArgumentException("Graph does not have both $from and $to nodes");
        }
        val nFrom = nodeMap[from]!!;
        val nTo = nodeMap[to]!!;
        val edge = mkEdge(nFrom, nTo);
        edge.weight = weight;
        edges.add(edge)
        // it's a set so this shouldn't matter if it's already connected
        nFrom.relatedEdges.add(edge);
        nTo.relatedEdges.add(edge);
        onMutate()
    };

    fun addNode(node: N) {
        if (node !in this) {
            addNewNode(node)
        }
    }

    fun addNewNode(node: N) {
        if (node in nodeMap) {
            throw IllegalArgumentException("Duplicate node $node")
        }
        val n = Node(node);
        nodes.add(n);
        nodeMap[node] = n;
        onMutate()
    }

    protected abstract fun mkEdge(from: Node<N>, to: Node<N>): Edge<N>;

    /**
     * implementers *MUST* call super()
     */
    protected open fun onMutate() {
        indexedNodes = null;
        relatedEdgeMap = null;
    }

    public abstract fun toDotRepr(): String;

    fun edgeIterator(): Iterator<Edge<N>> = edges.iterator();

    fun isOneNetwork(): Boolean {
        val visited = mutableSetOf<Node<N>>();
        fun visit(node: Node<N>) {
            if (!visited.add(node)) {
                return;
            }
            for (r in node.relatedNodes()) {
                visit(r);
            }
        }
        visit(nodes.first());
        return visited.size == nodes.size;
    }

    fun networks(): List<Network<N>> {
        val visited = mutableSetOf<Node<N>>();
        val networks = ArrayList<Network<N>>();
        fun visit(node: Node<N>, n: MutableSet<Node<N>>) {
            if (!visited.add(node)) {
                return;
            }
            n.add(node);
            for (r in node.relatedNodes()) {
                visit(r, n);
            }
        }
        for (node in nodeMap.values) {
            if (node in visited) {
                continue
            }
            val buf = HashSet<Node<N>>();
            visit(node, buf);
            if (buf.isNotEmpty()) {
                networks.add(Network(buf));
            }
        }
        return networks;
    }

    fun numUniquePathsBetween(start: N, end: N): Long = numUniquePathsBetween(this[start]!!, this[end]!!);
    fun numUniquePathsBetween(start: Node<N>, end: Node<N>): Long = numUniquePathsBetween(start) {
        it == end
    }

    fun numUniquePathsBetween(start: N, isEnd: (Node<N>) -> Boolean): Long =
        numUniquePathsBetween(this[start]!!, isEnd);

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

    operator fun get(node: N): Node<N>? = nodeMap[node];

    @JvmName("containsValue")
    operator fun contains(node: N): Boolean = node in nodeMap

    override fun contains(element: Node<N>): Boolean {
        return nodes.contains(element)
    }

    override fun containsAll(elements: Collection<Node<N>>): Boolean {
        return nodes.containsAll(elements);
    }

    override fun isEmpty(): Boolean {
        return nodes.isEmpty()
    }

    override fun iterator(): Iterator<Node<N>> {
        return nodes.iterator()
    }

    // FIXME: add preorder and postorder visit functions
    inline fun <T : Any> bfs(start: Node<N>, handleNode: (Node<N>, Int) -> T?): T? {
        val relMap = ensureIndexed();
        val nodeMap = indexedNodes!!;
        handleNode(start, 0)?.let {
            return it;
        }
        // hand-roll arrayDeque to avoid foced boxing via generics
        val queue = IntArray(size);
        val depth = IntArray(size);
        depth.fill(-1);
        var head = 0;
        var tail = 0;
        depth[start.idx] = 0;
        queue[tail++] = start.idx;
        while (head != tail) {
            val n = queue[head++];
            val nd = depth[n] + 1;
            for (c in relMap[n]) {
                if (depth[c] != -1) {
                    continue;
                }
                depth[c] = nd;
                handleNode(nodeMap[c], nd)?.let {
                    return it;
                }
                queue[tail++] = c;
            }
        }
        return null;
    }

    fun remove(node: Node<N>) {
        check(node in this) {
            "node($node) not in this graph"
        }
        check(nodeMap.remove(node.v) != null) {
            "node($node) not in node map"
        }
        check(nodes.remove(node)) {
            "node($node) not in node set"
        }
        for (e in node.relatedEdges) {
            this.edges.remove(e)
            if (e.isLoop()) {
                continue;
            }
            if (e.from != node) {
                e.from.relatedEdges.remove(e)
            } else if (e.to != node) {
                e.to.relatedEdges.remove(e)
            } else {
                error("unreachable")
            }
        }
        onMutate()
    }

    fun remove(node: N) = remove(this[node] ?: error("node $node not in this graph"))

    /**
     * returns the number of nodes in this graph
     */
    override val size: Int
        get() = nodes.size
}