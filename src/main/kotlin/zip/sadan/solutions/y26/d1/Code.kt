package zip.sadan.solutions.y26.d1

import zip.sadan.Solution
import zip.sadan.util.debug.Solved

private typealias TInput = List<String>

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 1
    private fun doSolve(input: TInput, shouldReverse: Boolean): Int {
        return input
            .map {
                it.toInt()
            }
            .groupingBy {
                it
            }
            .eachCount()
            .entries
            .sortedBy {
                it.value
            }
            .let {
                if (shouldReverse) {
                    it.reversed()
                } else {
                    it
                }
            }
            .map {
                it.key
            }
            .take(3)
            .reduce { acc, cur ->
                acc * cur
            }
    }

    @Solved("281965740")
    override fun part1(input: TInput): Any {
        return doSolve(input, true);
    }

    @Solved("143638748")
    override fun part2(input: TInput): Any = doSolve(input, false)
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}