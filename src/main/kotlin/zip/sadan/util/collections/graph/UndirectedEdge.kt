package zip.sadan.util.collections.graph

import java.util.Objects

class UndirectedEdge<N>(a: Node<N>, b: Node<N>) : Edge<N>(a, b) {
    override fun isDirected(): Boolean = false

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as UndirectedEdge<*>
        if (this.from != other.from && this.from != other.to) {
            return false;
        }
        if (this.to != other.to && this.to != other.from) {
            return false;
        }
        return true
    }

    override fun hashCode(): Int {
        var a = from.hashCode();
        var b = to.hashCode();
        if (b > a) {
            a = b.also { b = a }
        }
        return Objects.hash(a, b)
    }
}