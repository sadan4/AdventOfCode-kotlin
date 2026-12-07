package zip.sadan.solutions.y26.d7

import zip.sadan.Solution
import zip.sadan.util.collections.graph.DirectedGraph
import zip.sadan.util.debug.Solved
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
        // happens to work for our input, got lucky
        val p = input
            .parse()
            .toMap();
        val resolved = HashMap<String, Coord>();
        fun resolve(node: String): Coord = resolved.getOrPut(node) {
            val i = p[node]!!
            when (i) {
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

    override fun part2(input: TInput): Any? {
        val p = input
            .parse()
            .fold(mutableMapOf<String, ArrayList<Rule>>()) { acc, (id, rule) ->
                acc.getOrPut(id, ::ArrayList) += rule;
                acc
            };
        goAgain@ while (true) {
            for (v in p.values) {
                val a = ArrayList<Pair<String, String>>();
                doRename@ for (i in v) {
                    when (i) {
                        is Abs -> {}
                        is Between -> {
                            for (j in v) {
                                j as? Between ?: continue;
                                if (i.a == j.a && i.b != j.b) {
                                    a += i.b to j.b;
                                    break@doRename;
                                } else if (i.b == j.b && i.a != j.a) {
                                    a += i.a to j.a;
                                    break@doRename;
                                }
                            }
                        }

                        is Delta -> {
                            for (j in v) {
                                j as? Delta ?: continue;
                                if (i.d == j.d && i.from != j.from) {
                                    a += i.from to j.from;
                                    break@doRename;
                                }
                            }
                        }
                    }
                }
                if (a.isNotEmpty()) {
                    check(a.size == 1);
                    val [a, b] = a[0];
                    if (p[b]?.isNotEmpty() == true) {
                        p.getOrPut(a, ::ArrayList) += p[b]!!;
                    }
                    p.remove(b);
                    for (v in p.values.flatten()) {
                        when (v) {
                            is Abs -> {}
                            is Between -> {
                                if (v.a == b) {
                                    v.a = a
                                }
                                if (v.b == b) {
                                    v.b = a
                                }
                            }

                            is Delta -> {
                                if (v.from == b) {
                                    v.from = a
                                }
                            }
                        }
                    }
                    continue@goAgain;
                }
            }
            break;
        }
        val reverseRuleMap = HashMap<String, ArrayList<Pair<String, Op>>>();
        for ([id, rule] in input.parse()) {
            when (rule) {
                is Abs -> {}
                is Between -> {
                    reverseRuleMap.getOrPut(rule.a, ::ArrayList) += id to rule;
                    reverseRuleMap.getOrPut(rule.b, ::ArrayList) += id to rule;
                }

                is Delta -> {
                    reverseRuleMap.getOrPut(rule.from, ::ArrayList) += id to rule;
                }
            }
        }
        val resolved = HashMap<String, Coord>();

        fun tryResolve(node: String): Coord? = resolved.getOrPut(node) {
            val i = p[node]
                ?.asSequence()
                ?.minBy {
                    if (it is Abs) {
                        0
                    } else {
                        1
                    }
                } ?: return null;
            return@getOrPut when (i) {
                is Abs -> i.pos
                is Between -> {
                    val a = tryResolve(i.a) ?: return null;
                    val b = tryResolve(i.b) ?: return null;
                    (a + b) / 2
                }

                is Delta -> {
                    val o = tryResolve(i.from) ?: return null;
                    o + i.d
                }
            }
        }
        for (k in p.keys) {
            tryResolve(k)
        }
        val unresolvedKeys = LinkedHashSet<String>();
        for (k in p.keys) {
            if (k !in resolved) {
                unresolvedKeys += k;
            }
        }
        var prevSize = unresolvedKeys.size + 1;
        while (unresolvedKeys.isNotEmpty()) {
            if (unresolvedKeys.size == prevSize) {
                return "cycle detected";
            }
            prevSize = unresolvedKeys.size;
            val toAdd = HashSet<String>();
            for (k in unresolvedKeys) {
                if (tryResolve(k) != null) {
                    toAdd += k;
                    continue;
                }
                for ([lhs, op] in reverseRuleMap[k] ?: continue) {
                    when (op) {
                        is Between -> {
                            val (a, b) = op;
                            val lhs = tryResolve(lhs) ?: continue;
                            if (k == a) {
                                val cb = tryResolve(b) ?: continue;
                                val ca = lhs - (cb - lhs);
                                resolved[k] = cb
                                toAdd += k;
                            } else {
                                check(k == b);
                                val ca = tryResolve(a) ?: continue;
                                val cb = lhs + (lhs - ca);
                                resolved[k] = cb;
                                toAdd += k;
                            }
                            break
                        }

                        is Delta -> {
                            val (d, ok) = op;
                            check(ok == k);
                            val o = tryResolve(lhs) ?: continue;
                            resolved[k] = o - d;
                            toAdd += k;
                            break;
                        }
                    }
                }
            }
            unresolvedKeys.removeAll(toAdd);
        }


        return resolved["X"]
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}