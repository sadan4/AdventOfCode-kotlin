package zip.sadan.solutions.y26.d8

import zip.sadan.Solution
import zip.sadan.util.collections.pair.max
import zip.sadan.util.debug.Solved
import zip.sadan.util.input.UseFile
import zip.sadan.util.math.solveQuadratic
import java.io.File
import kotlin.math.ceil
import kotlin.math.max
import kotlin.text.map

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

private fun sumSeq(n: Long): Long = n * (n + 1) / 2;

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 8

    init {
        check(sumSeq(10L) == 55L);
    }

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
        val cur = StringBuilder(p.seed);
        while (cur.length < p.start + p.len) {
            val toAppend = cur.substring(N..N + N)
//            println(toAppend.map(p.seed::indexOf))
            cur.append(toAppend.reversed());
            ++N;
        }
        return cur.substring(p.start.toInt() - 1..<p.start.toInt() - 1 + p.len);
    }

    @Solved("frwhsgfdqfrwgsdh")
    override fun part2(input: TInput): Any? {
        val p = input.parse();
        p.start += 100000000000000;
        val final = ByteArray(p.len);
        var finalSize = 0;
        var N = 0;
        val maxSeqNo = findSeqNo(p.seed.length.toLong(), p.start - 2 + p.len)
        // it's faster to allocate 2x what we need and not break early
        // than to add a break in the hot loop
        val buf = ByteArray(maxSeqNo.toInt() * 4);
        var size = 0;
        for (b in p.seed.toByteArray(Charsets.US_ASCII)) {
            buf[size++] = b;
        }
        while (size < (maxSeqNo * 2) + 1) {
            for (i in N + N downTo N) {
                buf[size++] = buf[i];
            }
            ++N;
        }
        for (idx in p.start - 1..<p.start - 1 + p.len) {
            val seqNo = findSeqNo(p.seed.length.toLong(), idx)
            // absolute index instead of copying seqNo-1..(seqNo-1)*2 and reversing then indexing by offset
            val seqEnd = 2 * (seqNo - 1)
            val fci = (p.seed.length + sumSeq(seqNo - 1))
            val offset = idx - fci;
            final[finalSize++] = buf[(seqEnd - offset).toInt()];
        }
        return String(final);
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}