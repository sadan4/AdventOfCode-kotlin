package zip.sadan.util.twoD

import kotlin.math.pow
import kotlin.math.sqrt

data class Point3(val x: Long, val y: Long, val z: Long) {
    fun distanceTo(other: Point3): Double =
        sqrt(
            (x - other.x)
                .toDouble()
                .pow(2) + (y - other.y)
                .toDouble()
                .pow(2) + (z - other.z)
                .toDouble()
                .pow(2)
        )
}
