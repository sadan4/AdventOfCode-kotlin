package zip.sadan.util.collections.graph

import java.util.Spliterator
import java.util.function.Consumer
import java.util.function.IntFunction
import java.util.stream.Stream
import kotlin.collections.emptySet

class Network<N>(val nodes: Set<Node<N>>) : Collection<Node<N>> {
    override val size: Int
        get() = nodes.size

    override fun isEmpty(): Boolean = nodes.isEmpty()

    override fun contains(element: Node<N>): Boolean = nodes.contains(element)

    override fun iterator(): Iterator<Node<N>> = nodes.iterator()

    override fun containsAll(elements: Collection<Node<N>>): Boolean = nodes.containsAll(elements);

    override fun parallelStream(): Stream<Node<N>> = nodes.parallelStream();

    override fun spliterator(): Spliterator<Node<N>?> = nodes.spliterator();

    override fun stream(): Stream<Node<N>> = nodes.stream();

    override fun forEach(action: Consumer<in Node<N>>?) = nodes.forEach(action);

    override fun hashCode(): Int = nodes.hashCode();

    override fun toString(): String = nodes.toString();

    companion object {
        val EMPTY: Network<*> = Network<Unit>(emptySet())
        fun <N> single(node: Node<N>): Network<N> = Network(setOf(node))
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Network<*>

        return nodes == other.nodes
    }
}