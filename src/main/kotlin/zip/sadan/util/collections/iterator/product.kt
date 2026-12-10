package zip.sadan.util.collections.iterator

fun Iterator<Int>.product(): Int = asSequence().product();

fun Iterator<Long>.product(): Long = asSequence().product();

fun List<Double>.product(): Double = asSequence().product();

fun Sequence<Int>.product(): Int = fold(1) { a, b ->
    a * b
}

fun Sequence<Double>.product(): Double = fold(1.0) { a, b ->
    a * b
}

fun Sequence<Long>.product(): Long = fold(1L) { a, b ->
    a * b
}
