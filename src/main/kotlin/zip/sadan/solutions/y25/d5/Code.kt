package zip.sadan.solutions.y25.d5

import com.google.common.collect.BoundType
import com.google.common.collect.Range
import com.google.common.collect.TreeRangeSet
import zip.sadan.Solution
import zip.sadan.util.debug.Solved

private typealias TInput = String

private data class Thing(val freshRanges: List<Range<Long>>, val ids: List<Long>)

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
                    Range.closed(from.toLong(), to.toLong())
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
        val fresh = TreeRangeSet.create(i.freshRanges);
        return i.ids.count { it in fresh }
    }

    @Solved("348548952146313")
    override fun part2(input: TInput) = TreeRangeSet
        .create(input.parse().freshRanges)
        .asRanges()
        .sumOf {
            it.size()
        }

    private fun Range<Long>.size(): Long {
        check(hasUpperBound() && hasLowerBound());
        var l = lowerEndpoint();
        when (lowerBoundType()) {
            BoundType.OPEN -> ++l
            BoundType.CLOSED -> {}
        }
        var u = upperEndpoint();
        when (upperBoundType()) {
            BoundType.CLOSED -> ++u
            BoundType.OPEN -> {
            }
        }
        check(u >= l);
        return u - l;
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}