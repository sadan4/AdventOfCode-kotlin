package zip.sadan.solutions.y25.d11

import zip.sadan.Solution
import zip.sadan.util.collections.graph.DirectedGraph
import zip.sadan.util.debug.Solved

private typealias TInput = List<String>

class Code : Solution<TInput>() {
    override val year: Number = 25
    override val day: Number = 11

    fun TInput.parseDag(): DirectedGraph<String> {
        val g = DirectedGraph<String>();
        for (line in this) {
            if (line.isBlank()) {
                continue;
            }
            val (node, out) = line
                .trim()
                .split(": ")
            if (node !in g) {
                g.addNewNode(node);
            }
            for (o in out.split(" ")) {
                if (o !in g) {
                    g.addNewNode(o)
                }
                g.connect(node, o)
            }
        }
        check(g.isAcyclic()) {
            "graph is not acyclic"
        };
        return g;
    }

    @Solved("511")
    override fun part1(input: TInput): Any? = input
        .parseDag()
        .numUniquePathsBetween("you", "out")

    override fun part2(input: TInput): Any? {
        return ""
    }
}