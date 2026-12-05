package zip.sadan.solutions.y25.d5

import zip.sadan.Solution
import zip.sadan.util.collections.set.LongRangeSet
import zip.sadan.util.debug.Solved

private typealias TInput = String

private data class Thing(val freshRanges: List<LongRange>, val ids: List<Long>)

class Code : Solution<TInput>() {
    override val year: Number = 25
    override val day: Number = 5

    private fun String.parse(): Thing {
        val (ranges, ids) = split("\n\n");
        return Thing(
            freshRanges = ranges
                .lines()
                .map {
                    val (from, to) = it.split("-");
                    from.toLong()..to.toLong()
                },
            ids = ids
                .lines()
                .filter {
                    it.isNotBlank()
                }
                .map(String::toLong)
        );
    }

    @Solved("874")
    override fun part1(input: TInput): Any? {
        val i = input.parse();
        val fresh = LongRangeSet(i.freshRanges.iterator());
        return i.ids.count { it in fresh }
    }

    @Solved("348548952146313")
    override fun part2(input: TInput) = LongRangeSet(input.parse().freshRanges.iterator()).ranges().sumOf {
        it.endExclusive - it.first
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}