package zip.sadan.solutions.y26.d8

import zip.sadan.Solution
import zip.sadan.util.collections.pair.max
import zip.sadan.util.debug.Solved
import zip.sadan.util.input.UseFile
import zip.sadan.util.math.solveQuadratic
import java.io.File
import kotlin.math.ceil
import kotlin.math.max

private typealias TInput = List<String>

private data class Params(
    val seed: String,
    var start: Long,
    val len: Int,
)

private fun findSeqNo(seedLen: Long, idx: Long): Long {
    // sum(1..n) = n(n+1)/2
    // idx is an index, we want 1-based
    val n = (idx - seedLen) + 1;
    return ceil(solveQuadratic(1.0, 1.0, (-2 * n).toDouble()).max()).toLong()
}

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 8

    private fun TInput.parse(): Params = Params(
        seed = this[0]
            .trim()
            .split(": ")[1],
        start = this[1].split(": ")[1].toLong(),
        len = this[2].split(": ")[1].toInt()

    )

    @Solved("fhdfgshdrwgshqhd")
    override fun part1(input: TInput): Any? {
        val p = input.parse();
        var N = 0;
        var cur = p.seed;
        while (cur.length < p.start + p.len) {
            val toAppend = cur.substring(N..N + N)
            println(toAppend.map(p.seed::indexOf))
            cur += toAppend.reversed()
            ++N;
        }
        return cur.substring(p.start.toInt() - 1..<p.start.toInt() - 1 + p.len);
    }

    @UseFile("test.txt")
    override fun part2(input: TInput): Any? {
        val p = input.parse();
        println(findSeqNo(p.seed.length.toLong(), p.start - 2 + p.len))
        return null
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}