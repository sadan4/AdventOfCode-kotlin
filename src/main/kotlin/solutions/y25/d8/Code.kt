package zip.sadan.solutions.y25.d8

import util.input.UseFile
import zip.sadan.Solution
import zip.sadan.util.collections.graph.UndirectedGraph
import zip.sadan.util.collections.iterator.product
import zip.sadan.util.collections.list.pairPermutations
import zip.sadan.util.collections.list.pop
import zip.sadan.util.collections.list.uniquePairs
import zip.sadan.util.debug.Solved
import java.io.File
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

private typealias TInput = List<String>

data class Point3(val x: Long, val y: Long, val z: Long) : Comparable<Point3> {
    override fun compareTo(other: Point3): Int {
        var a = x.compareTo(other.x);
        if (a != 0) return a;
        a = y.compareTo(other.y);
        if (a != 0) return a;
        return z.compareTo(other.z);
    }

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

data class BoxPair(val a: Point3, val b: Point3, val distance: Double);

class Code : Solution<TInput>() {
    override val year: Number = 25
    override val day: Number = 8

    private fun TInput.parse(): MutableList<Point3> = mapTo(mutableListOf()) {
        val (x, y, z) = it
            .split(",")
            .map(String::toLong);
        Point3(x, y, z)
    }

    @Solved("81536")
    override fun part1(input: TInput): Any {
        val points = input.parse();
        val numConnections = if (points.size == 20) { // test1.txt
            10
        } else {
            1000
        };
        val graph = UndirectedGraph(points.iterator());
        points
            .uniquePairs()
            .map {
                var (a, b) = it;
                val d = a.distanceTo(b);
                if (d < 0) {
                    a = b.also { b = a };
                }
                BoxPair(a, b, d);
            }
            .sortedBy(BoxPair::distance)
            .take(numConnections)
            .forEach {
                graph.connect(it.a, it.b)
            }
        return graph
            .networks()
            .toMutableList()
            .sortedByDescending {
                it.size
            }
            .asSequence()
            .take(3)
            .map {
                it.size
            }
            .product()
    }

    @Solved("7017750530")
    override fun part2(input: TInput): Any? {
        val points = input.parse();
        val graph = UndirectedGraph(points.iterator());
        val l = points
            .uniquePairs()
            .map {
                var (a, b) = it;
                val d = a.distanceTo(b);
                if (d < 0) {
                    a = b.also { b = a };
                }
                BoxPair(a, b, d);
            }
            .sortedBy(BoxPair::distance)
            .takeWhile {
                // i have no idea how else to do this
                graph.networks().size > 1
            }
            .fold(null as BoxPair?) { _, it ->
                graph.connect(it.a, it.b);
                it
            }!!
        return l.a.x * l.b.x
    }
}