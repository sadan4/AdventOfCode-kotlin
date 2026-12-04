package zip.sadan.solutions.y26.d4

import zip.sadan.Solution
import zip.sadan.util.collections.list.padRightTo
import zip.sadan.util.collections.list.toCharList
import zip.sadan.util.debug.Solved
import zip.sadan.util.input.UseFile
import java.io.File

private typealias TInput = List<String>

private enum class Color {
    Red,
    Orange,
    Yellow,
    Green,
    Blue,
    Violet,
    Wild,
    ;

    companion object {
        fun parse(c: Char): Color = when (c) {
            'r' -> Red
            'o' -> Orange
            'y' -> Yellow
            'g' -> Green
            'b' -> Blue
            'v' -> Violet
            '?' -> Wild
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
        Wild -> "?"
    }
}

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 4

    private fun TInput.parse(): List<List<Color>> = map {
        it
            .toCharList()
            .map(Color::parse)
    }

    private fun computeSequence(s: List<Color>): Int {
        val buf =
            arrayOfNulls<Color>(s.size) // running buffer, we reuse this, but we keep it here to optimize allocations
        badSize@ for (i in 1..s.size) { // we will chunk over these indices
            buf.fill(
                Color.Wild,
                fromIndex = 0,
                toIndex = i
            ) // our buffer will be filled with junk, fill it with wildcards
            for (chunk in s
                .asSequence()
                .chunked(i)) {
                // xor impl
                for (idx in 0..<i) { // indices of our running buffer
                    // we may have a short chunk at the end
                    val curVal = chunk.getOrElse(idx) { Color.Wild } // instead of padding the buffer with Color.Wild, we can just do a nullable get
                    if (buf[idx] == Color.Wild) { // the current col is wild, so it doesn't matter what curVal is, set it
                        buf[idx] = curVal;
                    } else if (curVal == Color.Wild || curVal == buf[idx]) { // we are either a wildcard or we match
                        // noop
                    } else {
                        continue@badSize // there is a mismatch, `i` can't be a valid size
                    }
                }
            }
            return i // because we didn't bail above, we have the correct size. replace this with a slice of buf if you want the instructions themselves
        }
        error("this should never be reached because the s.size case should always work")
    }

    @Solved("7928")
    override fun part1(input: TInput): Any? = input
        .parse()
        .sumOf {
            computeSequence(it)
        }

    @Solved("1844")
    override fun part2(input: TInput): Any? = part1(listOf(input.joinToString(separator = "")))
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}