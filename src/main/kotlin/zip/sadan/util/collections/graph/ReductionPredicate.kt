package zip.sadan.util.collections.graph

fun interface ReductionPredicate<N> {
    /**
     * true if the chain [a] -> [b] -> [c] can be reduced to a single edge of [a] -> [c]
     */
    fun canReduce(a: Node<N>, b: Node<N>, c: Node<N>): Boolean
}