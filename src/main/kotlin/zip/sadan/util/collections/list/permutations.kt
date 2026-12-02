package zip.sadan.util.collections.list

import kotlin.collections.indices

fun <T> List<T>.pairPermutations(): Sequence<Pair<T, T>> = sequence {
    val l = this@pairPermutations
    for (i in l.indices) {
        for (j in l.indices) {
            if (i == j) {
                continue;
            }
            yield(l[i] to l[j])
        }
    }
}

fun <T> List<T>.uniquePairs(): Sequence<Pair<T, T>> = sequence {
    val l = this@uniquePairs;
    for (i in l.indices) {
        for (j in i + 1 until l.size) {
            yield(l[i] to l[j])
        }
    }
}
