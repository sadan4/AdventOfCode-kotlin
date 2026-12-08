package zip.sadan.solutions.y26.d7

import com.microsoft.z3.IntNum
import zip.sadan.Solution
import zip.sadan.util.collections.graph.DirectedGraph
import zip.sadan.util.debug.Solved
import zip.sadan.util.math.z3.Z3Context
import zip.sadan.util.math.z3.z3
import zip.sadan.util.regex.capture
import zip.sadan.util.twoD.Coord
import kotlin.math.max

private typealias TInput = List<String>

private sealed interface Rule;
private sealed interface Op : Rule;

private data class Abs(var pos: Coord) : Rule;
private data class Delta(val d: Coord, var from: String) : Op
private data class Between(var a: String, var b: String) : Op;

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 7
    private val ABS_REGEX = Regex("(\\w+) is at (\\d+),(\\d+)");
    private val REL_REGEX = Regex("(\\w+) is ([+-]\\d+),([+-]\\d+) from (\\w+)")
    private val BETWEEN_REGEX = Regex("(\\w+) is between (\\w+) and (\\w+)")

    private fun TInput.parse(): List<Pair<String, Rule>> = filter {
        it.isNotBlank()
    }
        .map {
            it
                .capture(ABS_REGEX)
                ?.let { [name, x, y] ->
                    return@map name!!.value to Abs(Coord(x!!.value.toInt(), y!!.value.toInt()))
                }
            it
                .capture(REL_REGEX)
                ?.let { [name, dx, dy, from] ->
                    return@map name!!.value to Delta(Coord(dx!!.value.toInt(), dy!!.value.toInt()), from!!.value)
                }
            it
                .capture(BETWEEN_REGEX)
                ?.let { [name, a, b] ->
                    return@map name!!.value to Between(a!!.value, b!!.value)
                }
            error("failed to match $it")
        }

    @Solved("(14174, 16656)")
    override fun part1(input: TInput): Any? {
        // happens to work for our input(some have duplicate LHS entries), got lucky
        val p = input
            .parse()
            .toMap();
        val resolved = HashMap<String, Coord>();
        fun resolve(node: String): Coord = resolved.getOrPut(node) {
            when (val i = p[node]!!) {
                is Abs -> i.pos
                is Between -> {
                    val a = resolve(i.a)
                    val b = resolve(i.b);
                    (a + b) / 2
                }

                is Delta -> {
                    val o = resolve(i.from);
                    o + i.d
                }
            }
        }
        return resolve("SHOVEL")
    }

    @Solved("(11427, 19352)")
    override fun part2(input: TInput): Any? {
        val p = input.parse()
        var x = 0;
        var y = 0;
        z3 {
            for ([lhsStr, rhs] in p) {
                val lhs = mkVar(lhsStr)
                when (rhs) {
                    is Abs -> {
                        add(lhs eq rhs.pos.x)
                    }

                    is Between -> {
                        // lhs == (a + b) / 2
                        // rearrange to avoid division
                        add(lhs * 2 eq mkVar(rhs.a) + mkVar(rhs.b))
                    }

                    is Delta -> {
                        add(lhs eq mkVar(rhs.from) + rhs.d.x)
                    }
                }
            }
            x = solveInt("X")!!;
        }
            .close()
        z3 {
            for ([lhsStr, rhs] in p) {
                val lhs = mkVar(lhsStr)
                when (rhs) {
                    is Abs -> {
                        add(lhs eq rhs.pos.y)
                    }

                    is Between -> {
                        add(lhs eq (mkVar(rhs.a) + mkVar(rhs.b)) / 2)
                    }

                    is Delta -> {
                        add(lhs eq mkVar(rhs.from) + rhs.d.y)
                    }
                }
            }
            y = solveInt("X")!!;
        }
            .close()
        return Coord(x, y);
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}