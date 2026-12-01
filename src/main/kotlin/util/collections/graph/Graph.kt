package zip.sadan.util.collections.graph

abstract class Graph<N> : Collection<Node<N>> {
    private val nodes = mutableSetOf<Node<N>>();
    private val edges = mutableSetOf<Edge<N>>();
    private val nodeMap = mutableMapOf<N, Node<N>>();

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
    };

    fun addNewNode(node: N) {
        if (node in nodeMap) {
            throw IllegalArgumentException("Duplicate node $node")
        }
        val n = Node(node);
        nodes.add(n);
        nodeMap[node] = n;
    }

    protected abstract fun mkEdge(from: Node<N>, to: Node<N>): Edge<N>;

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

    override val size: Int
        get() = nodes.size
}