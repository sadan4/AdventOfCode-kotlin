package zip.sadan.solutions.y25.d11

import zip.sadan.Solution
import zip.sadan.util.collections.graph.DirectedGraph
import zip.sadan.util.collections.iterator.product
import zip.sadan.util.debug.Solved
import zip.sadan.util.debug.debug
import zip.sadan.util.input.UseFile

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

    @Solved("458618114529380")
    override fun part2(input: TInput): Any? {
        val dag = input.parseDag();
        val topsort = dag.topsort();
        return sequenceOf("svr", "fft", "dac", "out")
            .map {
                dag[it]!!
            }
            .sortedBy(topsort::indexOf)
            .windowed(2)
            .map { [a, b] ->
                dag.numUniquePathsBetween(a, b)
            }
            .product()
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}