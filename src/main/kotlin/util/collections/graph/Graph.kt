package zip.sadan.util.collections.graph

abstract class Graph<N> : Collection<Node<N>> {
    private val nodes = mutableSetOf<Node<N>>();
    private val edges = mutableSetOf<Edge<N>>();
    private val nodeMap = mutableMapOf<N, Node<N>>();

    fun connect(from: N, to: N) = edges.add(mkEdge(from, to));

    fun addNewNode(node: N) {
        if (node in nodeMap) {
            throw IllegalArgumentException("Duplicate node $node")
        }
        val n = Node(node);
        nodes.add(n);
        nodeMap[node] = n;
    }

    protected abstract fun mkEdge(from: N, to: N): Edge<N>;

    operator fun get(node: N): Node<N>? = nodeMap[node];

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