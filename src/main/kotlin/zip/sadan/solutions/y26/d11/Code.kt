package zip.sadan.solutions.y26.d11

import zip.sadan.Solution
import zip.sadan.util.collections.set.RangeSet
import zip.sadan.util.debug.Solved
import zip.sadan.util.math.Interval
import zip.sadan.util.math.Interval.Companion.intersect
import zip.sadan.util.regex.capture

private typealias TInput = List<String>

private sealed interface Cond {
    fun check(acc: Long): Boolean;
    fun split(): Pair<Interval, Interval?>;
    data class Gt(val than: Long) : Cond {
        override fun check(acc: Long): Boolean = acc > than;
        override fun split() =
            Interval(this.than + 1..Long.MAX_VALUE) to Interval(Long.MIN_VALUE..this.than)
    }

    data class Lt(val than: Long) : Cond {
        override fun check(acc: Long): Boolean = acc < than;
        override fun split(): Pair<Interval, Interval?> =
            Interval(Long.MIN_VALUE..<this.than) to Interval(this.than..Long.MAX_VALUE)
    }

    object Default : Cond {
        override fun check(acc: Long): Boolean = true
        override fun split() = Interval(Long.MIN_VALUE..Long.MAX_VALUE) to null
    }
}

private sealed interface Rule {
    fun apply(acc: Long): Long;

    fun mkb4(i: OpenEndRange<Long>): Interval;
    val cond: Cond;

    data class Plus(val d: Long, override val cond: Cond = Cond.Default) : Rule {
        override fun apply(acc: Long): Long = if (cond.check(acc)) {
            acc + d
        } else {
            acc
        }

        override fun mkb4(i: OpenEndRange<Long>): Interval = Interval(i.start - d, i.endExclusive - 1 - d)
    }

    data class Minus(val d: Long, override val cond: Cond = Cond.Default) : Rule {
        override fun apply(acc: Long): Long = if (cond.check(acc)) {
            d - acc
        } else {
            acc
        }

        override fun mkb4(i: OpenEndRange<Long>): Interval = Interval(d - (i.endExclusive - 1), d - i.start)
    }
}

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 11

    private fun TInput.parse(): List<Rule> = map {
        val cond = it
            .capture(CondRegex)
            ?.let { [glt, than] ->
                if (glt?.value == ">") {
                    Cond.Gt(than!!.value.toLong())
                } else {
                    Cond.Lt(than!!.value.toLong())
                }
            } ?: Cond.Default
        it
            .capture(PlusRegex)
            ?.let { [d] ->
                return@map Rule.Plus(d!!.value.toLong(), cond)
            }
        it
            .capture(MinusRegex)
            ?.let { [d] ->
                return@map Rule.Minus(d!!.value.toLong(), cond)
            }
        error("no rule found for $it")
    }

    @Solved("8326563")
    override fun part1(input: TInput): Any? {
        var start = 2026L;
        for (rule in input.parse()) {
            start = rule.apply(start);
        }
        return start
    }

    @Solved("133540831879376")
    override fun part2(input: TInput): Any? {
        var ivls = RangeSet(listOf(2026L..2026L));
        input
            .parse()
            .asReversed()
            .forEach { rule ->
                val [consequent, alternate] = rule.cond.split()
                val next = RangeSet<Long>();
                for (r in ivls.ranges()) {
                    next += rule.mkb4(r) intersect consequent
                    if (alternate != null) {
                        next += r intersect alternate
                    }
                }
                ivls = next;
            }
        return ivls
            .ranges()
            .sumOf {
                it.endExclusive - it.start
            }
    }

    companion object {
        private val CondRegex = Regex("""if acc ([><]) (-?\d+)""")
        private val PlusRegex = Regex("""acc \+ (-?\d+)""")
        private val MinusRegex = Regex("""(-?\d+) - acc""")
    }
}

private fun main() {
    repeat(20) {
        zip.sadan.runWithInstance(Code())
    }
}