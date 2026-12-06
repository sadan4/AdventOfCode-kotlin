package zip.sadan.solutions.y26.d6

import zip.sadan.Solution
import zip.sadan.util.collections.graph.UndirectedGraph
import zip.sadan.util.debug.Solved

private typealias TInput = List<String>

private data class Light(val id: Int, val connections: List<Int>);

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 6

    private fun TInput.parse() = map {
        val [id, cons] = it.split("-");
        Light(
            id.toInt(),
            cons
                .split(",")
                .map(String::toInt)
        )
    }

    @Solved("1072")
    override fun part1(input: TInput): Any? {
        val lights = input.parse();
        val g = UndirectedGraph<Int>();
        for ((val id, val connections) in lights) {
            if (id !in g) {
                g.addNewNode(id)
            }
            for (c in connections) {
                if (c !in g) {
                    g.addNewNode(c);
                }
                g.connect(id, c);
            }
        }
        val corners = g.filter {
            it.relatedEdges.size == 2
        }
        val distMap = HashMap<Int, ArrayList<Int>>();
        for (c in corners) {
            g.bfs(c) { node, depth ->
                distMap
                    .getOrPut(node.v, ::ArrayList)
                    .add(depth)
                false
            }
        }
        return distMap
            .entries
            .first { [_, v] ->
                val d = v[0];
                v.all {
                    it == d
                }
            }
            .key
    }

    override fun part2(input: TInput): Any? {
        return ""
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}