package zip.sadan.solutions.y26.d5

import zip.sadan.Solution
import zip.sadan.util.collections.list.permutationsWithReplacement
import zip.sadan.util.debug.Solved
import zip.sadan.util.math.leftFoldDigits
import zip.sadan.util.math.mapDigits

private typealias TInput = String

private sealed interface Op {
    fun apply(cur: Int): Int;
};

private data class Append(val num: Int) : Op {
    override fun apply(cur: Int): Int = cur * 10 + num;

};
private data class Mult(val num: Int) : Op {
    override fun apply(cur: Int): Int = cur * num

}

private data class Div(val num: Int) : Op {
    override fun apply(cur: Int): Int = cur / num;
}

private data class Replace(val from: Int, val to: Int) : Op {
    override fun apply(cur: Int): Int = if (cur == 0 && from == 0) to else cur.mapDigits {
        if (it == from) {
            to
        } else {
            it
        }
    }
}

private object Oct : Op {
//    override fun apply(cur: Int): Int = cur.leftFoldDigits(init = 0, radix = 8) { cur, d ->
//        cur * 10 + d
//    }
    override fun apply(cur: Int): Int = cur.toString(8).toInt()
}

private object Bksp : Op {
    override fun apply(cur: Int): Int = cur / 10
};


class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 5

    init {
        check(Oct.apply(123) == 173)
        check(Oct.apply(173) == 255)
        check(Bksp.apply(26) == 2)
        check(Replace(0, 5).apply(0) == 5)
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
                        .map(String::toInt);
                    Replace(from, to)
                } else {
                    Append(it.toInt())
                }

                '*' -> Mult(
                    it
                        .substring(1)
                        .toInt()
                )

                '/' -> Div(
                    it
                        .substring(1)
                        .toInt()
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
        // the highest number we can make with three instructions is [9][9][9]
        val seen = BooleanArray(1000);
        for (seq in instrs.permutationsWithReplacement(3)) {
            var cur = 0;
            for (instr in seq) {
                cur = instr.apply(cur)
                seen[cur] = true;
            }
        }
        return seen.foldIndexed(0) { index, acc, bool ->
            if (bool) {
                index + acc
            } else {
                acc
            }
        }
    }

    @Solved("40180768")
    override fun part2(input: TInput): Any? {
        val instrs = input.parse();
        val seen = BooleanArray(size = 10000)
        fun dfs(o: Int) {
            for (i in instrs) {
                val n = i.apply(o);
                if (n > 9999 || seen[n]) {
                    continue;
                }
                seen[n] = true
                dfs(n);
            }
        }
        for (i in instrs) {
            val n = i.apply(0);
            seen[n] = true;
            dfs(n);
        }
        return seen.foldIndexed(0) { index, acc, bool ->
            if (bool) {
                index + acc
            } else {
                acc
            }
        }
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}