package zip.sadan.solutions.y26.d6

import zip.sadan.Solution
import zip.sadan.util.collections.graph.Node
import zip.sadan.util.collections.graph.SquareUndirectedGraph
import zip.sadan.util.debug.Solved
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

fun <T> SquareUndirectedGraph<T>.triangulate(
    points: List<Pair<Node<T>, Coord>>,
    goal: Node<T>,
): Coord? {
    val sets = Array(points.size) {
        HashSet<Coord>()
    }
    val ds = points.map {
        it to bfs(it.first) { node, depth ->
            if (node === goal) {
                depth
            } else {
                null
            }
        }!!
    };
    for (i in ds.zip(sets)) {
        val coord = i.first.first.second;
        val d = i.first.second;
        val points = i.second;
        for (c in coord.withManhattanRadius(d)) {
            points += c
        }
    }
    val guh = sets.reduce<Set<Coord>, HashSet<Coord>> { acc, cur ->
        acc intersect cur
    };
    return if (guh.size == 1) {
        guh
            .iterator()
            .next()
    } else {
        println(guh);
        null
    }
}

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 6


    @Solved("1072")
    override fun part1(input: TInput): Any? {
        val g = buildGraph(input);
        val distMap = HashMap<Int, ArrayList<Int>>();
        for (c in g.corners()) {
            g.bfs(c) { node, depth ->
                distMap
                    .getOrPut(node.v, ::ArrayList)
                    .add(depth)
                null
            }
        }
        return distMap.entries.first { [_, v] ->
            val d = v[0];
            v.all {
                it == d
            }
        }.key
    }

    @Solved("(31, 38)")
    override fun part2(input: TInput): Any? {
        val g = buildGraph(input);
        val corners = g.corners();
        val knownPoints = arrayListOf(
            g[1]!! to Coord(47, 30),
            g[2]!! to Coord(29, 59),
            g[3]!! to Coord(56, 35),
        )
        // build out our known points to triangulate with
        repeat(4) {
            for (k in knownPoints.toList()) {
                for (goal in k.first.relatedNodes()) {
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