@file:OptIn(ExperimentalStdlibApi::class)

package zip.sadan.solutions.y26.d6

import zip.sadan.Solution
import zip.sadan.util.collections.graph.Node
import zip.sadan.util.collections.graph.SquareUndirectedGraph
import zip.sadan.util.collections.list.padRightTo
import zip.sadan.util.debug.Solved
import zip.sadan.util.input.UseFile
import zip.sadan.util.twoD.Coord

private typealias TInput = List<String>

private data class Light(val id: Int, val connections: List<Int>);

private fun buildGraph(input: TInput): SquareUndirectedGraph<Int> {
    val lights = input.parse();
    val g = SquareUndirectedGraph<Int>();
    for ((val id, val connections) in lights) {
        g.addNode(id)
        for (c in connections) {
            g.addNode(c)
            g.connect(id, c);
        }
    }
    return g;
}

private fun TInput.parse() = map {
    val [id, cons] = it.split("-");
    Light(
        id.toInt(),
        cons
            .split(",")
            .map(String::toInt)
    )
}

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 6


    @Solved("1072")
    override fun part1(input: TInput): Any? {
        val g = buildGraph(input);
        val distMaps = arrayOfNulls<IntArray>(3);
        for ([idx, c] in g
            .corners()
            .dropLast(1)
            .withIndex()) {
            distMaps[idx] = g.makeDistMap(c);
        }
        @Suppress("UNCHECKED_CAST")
        distMaps as Array<IntArray>;
        for (i in g.indices) {
            if (distMaps[0][i] == distMaps[1][i] && distMaps[1][i] == distMaps[2][i]) {
                return g.indexedNodes!![i].v
            }
        }
        return -1
    }

    @Solved("(31, 38)")
    override fun part2(input: TInput): Any? {
        val g = buildGraph(input);
        val knownPoints = linkedMapOf(
            g[1]!! to Coord(47, 30),
            g[2]!! to Coord(29, 59),
            g[3]!! to Coord(56, 35),
        )
        // build out our known points to triangulate with
        repeat(4) {
            for (k in knownPoints.keys.toList()) {
                for (goal in k.relatedNodes()) {
                    if (goal in knownPoints) {
                        continue
                    }
                    val n = g.triangulate(knownPoints, goal)
                    if (n != null) {
                        knownPoints += goal to n;
                    }
                }
            }
        }
        return g.triangulate(knownPoints, g[2026]!!);
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}