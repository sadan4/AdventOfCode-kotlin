package zip.sadan.util.math

import kotlin.math.sqrt

/**
 * solves a quadratic equation given the coefficients [a], [b] and [c]
 *
 * [Pair.first] is the positive answer, [Pair.second] is the negative answer
 */
fun solveQuadratic(a: Double, b: Double, c: Double): Pair<Double, Double> {
    // x=\frac{-b\pm\sqrt{b^2-4ac}}{2a}
    val a2 = a * 2;
    val nb = -b;
    val disc = sqrt(b * b - 4 * a * c);
    return (nb + disc) / a2 to (nb - disc) / a2
}