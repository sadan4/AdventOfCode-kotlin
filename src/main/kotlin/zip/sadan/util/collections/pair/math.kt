package zip.sadan.util.collections.pair

import kotlin.math.max

fun Pair<Int, Int>.mult() = first * second
fun Pair<Int, Int>.sum() = first + second
fun Pair<Int, Int>.div() = first / second
fun Pair<Int, Int>.sub() = first - second
fun Pair<Double, Double>.max() = max(first, second)