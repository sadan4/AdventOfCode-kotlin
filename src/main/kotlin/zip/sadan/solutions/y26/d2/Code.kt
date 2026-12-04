package zip.sadan.solutions.y26.d2

import zip.sadan.Solution
import zip.sadan.util.collections.list.toCharList
import zip.sadan.util.debug.Solved
import java.util.EnumMap

private typealias TInput = String

private enum class Color {
    Red,
    Orange,
    Yellow,
    Green,
    Blue,
    Violet;

    companion object {
        fun parse(c: Char): Color = when (c) {
            'r' -> Red
            'o' -> Orange
            'y' -> Yellow
            'g' -> Green
            'b' -> Blue
            'v' -> Violet
            else -> throw IllegalArgumentException("Unknown color character: $c")
        }
    }

    override fun toString(): String = when (this) {
        Red -> "r"
        Orange -> "o"
        Yellow -> "y"
        Green -> "g"
        Blue -> "b"
        Violet -> "v"
    }
}

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 2

    private fun String.instrs() = trim()
        .toCharList()
        .map(Color::parse)

    private fun doCount(instrs: List<Color>): Int {
        var cur = Color.Red;
        var total = 0;
        for (i in instrs) {
            total += if (cur == i) {
                6; // num members
            } else if (i.ordinal < cur.ordinal) {
                (i.ordinal + 6) - cur.ordinal;
            } else {
                i.ordinal - cur.ordinal;
            }
            cur = i
        }
        return total
    }

    @Solved("3665")
    override fun part1(input: TInput): Any? = doCount(input.instrs())

    @Solved("6031")
    override fun part2(input: TInput): Any? {
        val i = input.instrs();
        val counts = i.fold(EnumMap<Color, Int>(Color::class.java)) { acc, cur ->
            if (cur !in acc) {
                acc[cur] = 1
            } else {
                acc[cur] = acc[cur]!! + 1;
            }
            acc
        }
        val pOrder = listOf(Color.Red, Color.Violet, Color.Blue, Color.Green, Color.Yellow, Color.Orange);
        val sorted = ArrayList<Color>(i.size);
        for (p in pOrder) {
            repeat(counts[p] ?: 0) { _ ->
                sorted.add(p)
            }
        }
        return doCount(sorted);
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}