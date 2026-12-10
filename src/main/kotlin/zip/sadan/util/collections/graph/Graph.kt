package zip.sadan.util.collections.graph

import java.util.PriorityQueue

/**
 * A graph keyed by node value: each [N] maps to a [Node].
 */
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

    /**
     * Assigns each node a dense [Node.idx] and returns its neighbor indices, ignoring direction and self-loops.
     * Cached until the next mutation.
     */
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

    /**
     * Both values must already be nodes. Edge equality ignores weight, so reconnecting
     * an existing pair keeps the original edge and drops the new [weight].
     */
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
        nFrom.relatedEdges.add(edge);
        nTo.relatedEdges.add(edge);
        onMutate()
    };

    /** No-op if [node] already exists; see [addNewNode] for the strict version. */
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
     * Drops the index cache used by [bfs]. Implementers *MUST* call super().
     */
    protected open fun onMutate() {
        indexedNodes = null;
        relatedEdgeMap = null;
    }

    public abstract fun toDotRepr(): String;

    fun edgeIterator(): Iterator<Edge<N>> = edges.iterator();

    /**
     * True if every node is reachable from every other, ignoring direction.
     */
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

    /** Connected components, ignoring direction. Recursive, like [isOneNetwork]. */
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
    /**
     * Breadth first search from [start], ignoring direction. [handleNode] gets each node with its depth from [start]
     * (start is 0); the first non-null result stops the search and is returned.
     */
    inline fun <T : Any> bfs(start: Node<N>, handleNode: (Node<N>, Int) -> T?): T? {
        val relMap = ensureIndexed();
        val nodeMap = indexedNodes!!;
        handleNode(start, 0)?.let {
            return it;
        }
        // hand-roll arrayDeque to avoid forced boxing via generics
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

    /** Removes [node] and every edge touching it. */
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

    /**
     * reduce the graph based on the ReductionPredicate
     */
    private fun doReduce(p: ReductionPredicate<N>): Boolean {
        val it = nodes.iterator();
        var didChange = false;
        while (it.hasNext()) {
            val n = it.next();
            if (n.relatedEdges.size != 2 || n.relatedEdges.any { it.isLoop() }) {
                continue;
            }
            val (a, c) = if (this is DirectedGraph<N>) {
                listOf(
                    n
                        .parents()
                        .single(),
                    n
                        .children()
                        .single()
                )
            } else {
                check(this is UndirectedGraph<N>);
                n
                    .relatedNodes()
                    .toList()
            }
            if (p.canReduce(a, n, c)) {
                didChange = true;
                var totalWeight = 0.0;
                for (e in n.relatedEdges) {
                    a.relatedEdges -= e;
                    c.relatedEdges -= e;
                    totalWeight += e.weight;
                    this.edges -= e;
                }
                this.nodeMap.remove(n.v);
                it.remove();
                connect(a.v, c.v, totalWeight);
            }
        }
        return didChange;
    }

    fun reduce(p: ReductionPredicate<N>) {
        var loop = true;
        while (loop) {
            loop = doReduce(p);
        }
    }

    private data class DijkstraPqEntry<N>(val node: Node<N>, val p: Double) : Comparable<DijkstraPqEntry<N>> {
        override fun compareTo(other: DijkstraPqEntry<N>): Int = this.p.compareTo(other.p);
    }

    private data class Path<N>(var parent: Node<N>?, var distance: Double);

    /**
     * dagre impl is insane, fix
     */
    // FIXME: directed vs undirected
    // this impl is only for undirected
    fun dijkstra(source: Node<N>): Map<Node<N>, Double> {
        val pq = PriorityQueue<DijkstraPqEntry<N>>();
        val recentPriority = mutableMapOf<Node<N>, Double>();
        val results = mutableMapOf<Node<N>, Path<N>>();
        lateinit var v: Node<N>;
        lateinit var vEntry: Path<N>;
        fun enqueue(e: DijkstraPqEntry<N>) {
            pq.add(e);
            recentPriority[e.node] = e.p;
        }

        fun updateNeighbors(edge: Edge<N>) {
            val w = if (edge.from !== v) edge.from else edge.to;
            val wEntry = results[w]!!;
            val weight = edge.weight;
            val distance = vEntry.distance + weight;
            require(weight >= 0) {
                "dijkstra does nota allow negative edge weights: $edge"
            }

            if (distance < wEntry.distance) {
                wEntry.distance = distance;
                wEntry.parent = v;
                enqueue(DijkstraPqEntry(w, distance));
            }
        }
        for (v in nodes) {
            val distance = if (v === source) 0.0 else Double.POSITIVE_INFINITY;
            results[v] = Path(null, distance);
            enqueue(DijkstraPqEntry(v, distance));
        }
        while (pq.isNotEmpty()) {
            val tmp = pq.poll();
            v = tmp.node;
            if (recentPriority[v]!! != tmp.p) {
                continue;
            }
            val entry = results[v]!!;
            // this smells
            if (entry.distance == Double.POSITIVE_INFINITY) {
                break;
            }
            vEntry = entry;
            v.relatedEdges.forEach(::updateNeighbors)
        }
        return results.mapValues {
            it.value.distance
        }
    }
}