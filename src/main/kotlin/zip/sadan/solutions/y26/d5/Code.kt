package zip.sadan.solutions.y26.d5

import zip.sadan.Solution
import zip.sadan.util.collections.list.permutationsWithReplacement
import zip.sadan.util.debug.Solved
import zip.sadan.util.input.UseFile
import zip.sadan.util.math.countDigits
import zip.sadan.util.math.mapDigits
import zip.sadan.util.math.pow

private typealias TInput = String

private sealed interface Op {
    fun apply(cur: Long): Long;
};

data class Append(val num: Long) : Op {
    override fun apply(cur: Long): Long = cur * 10 + num;

};
data class Mult(val num: Long) : Op {
    override fun apply(cur: Long): Long = cur * num

}

data class Div(val num: Long) : Op {
    override fun apply(cur: Long): Long = cur / num;
}

data class Replace(val from: Long, val to: Long) : Op {
    override fun apply(cur: Long): Long = if (cur == 0L && from == 0L) to else cur.mapDigits {
        if (it == from) {
            to
        } else {
            it
        }
    }
}

object Oct : Op {
    // FIXME: replace with pure numerical approach
    override fun apply(c: Long): Long = c
        .toString(8)
        .toLong()
};
object Bksp : Op {
    override fun apply(cur: Long): Long = cur / 10
};


class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 5

    init {
        check(Oct.apply(123L) == 173L)
        check(Oct.apply(173L) == 255L)
        check(123L.mapDigits {
            it + 1
        } == 234L);
        check(404L.mapDigits {
            it + 1
        } == 515L)
        check(404L.mapDigits {
            if (it == 0L) {
                4L
            } else {
                it
            }
        } == 444L)
        check(Bksp.apply(26L) == 2L)
        check(Replace(0L, 5L).apply(0L) == 5L)
    }

    private fun TInput.parse(): List<Op> = trim()
        .trimStart('[')
        .trimEnd(']')
        .split("] [")
        .map {
            when (it.first()) {
                in '0'..'9' -> if (it.contains("->")) {
                    val [from, to] = it
                        .split("->")
                        .map(String::toLong);
                    Replace(from, to)
                } else {
                    Append(it.toLong())
                }

                '*' -> Mult(
                    it
                        .substring(1)
                        .toLong()
                )

                '/' -> Div(
                    it
                        .substring(1)
                        .toLong()
                )

                else -> when (it) {
                    "oct" -> Oct
                    "bksp" -> Bksp
                    else -> error("unknown op $it")
                }
            }
        }

    @Solved("17676")
    override fun part1(input: TInput): Any? {
        val instrs = input.parse();
        val seen = hashSetOf(0L)
        for (seq in instrs.permutationsWithReplacement(3)) {
            var cur = 0L;
            for (instr in seq) {
                cur = instr.apply(cur)
                seen.add(cur)
            }
        }
        return seen.sum()
    }

    @Solved("40180768")
    override fun part2(input: TInput): Any? {
        val instrs = input.parse();
        val seen = hashSetOf(0L);
        // seed
        for (i in instrs) {
            seen += i.apply(0L);
        }
        fun dfs(o: Long) {
            for (i in instrs) {
                val n = i.apply(o);
                if (n > 9999L || n in seen) {
                    continue;
                }
                seen += n;
                dfs(n);
            }
        }
        for (seed in seen.toList()) {
            dfs(seed)
        }
        return seen.sum()
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}