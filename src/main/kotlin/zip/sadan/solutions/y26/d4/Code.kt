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

    private fun computeSequence(s: List<Color>): Array<Color> {
        badSize@ for (i in 1..s.size) {
            val buf = arrayOfNulls<Color>(i)
            buf.fill(Color.Wild)
            for (chunk in s
                .asSequence()
                .chunked(i)
                .map { it.toMutableList() }) {
                // we may have a short chunk at the end
                chunk.padRightTo(i, Color.Wild)
                // xor impl
                for (idx in 0..<i) {
                    if (buf[idx] == Color.Wild) {
                        buf[idx] = chunk[idx];
                    } else if (chunk[idx] == Color.Wild || chunk[idx] == buf[idx]) {
                        // noop
                    } else {
                        continue@badSize
                    }
                }
            }
            @Suppress("UNCHECKED_CAST")
            return buf as Array<Color>;
        }
        error("this should never be reached because the s.size case should always work")
    }

    @Solved("7928")
    override fun part1(input: TInput): Any? = input
        .parse()
        .sumOf {
            computeSequence(it).size
        }

    @Solved("1844")
    override fun part2(input: TInput): Any? {
        return part1(listOf(input.joinToString(separator = "")))
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}