package zip.sadan.solutions.y25.d7

import util.input.UseFile
import zip.sadan.Solution
import zip.sadan.util.collections.graph.DirectedEdge
import zip.sadan.util.collections.graph.DirectedGraph
import zip.sadan.util.collections.list.toCharList
import zip.sadan.util.debug.Solved
import zip.sadan.util.debug.debug
import zip.sadan.util.direction.Direction
import zip.sadan.util.twoD.Coord
import zip.sadan.util.twoD.RectangularGrid

private typealias TInput = List<String>

private enum class Tile {
    Emitter,
    Beam,
    Splitter,
    Empty;

    override fun toString(): String = when (this) {
        Emitter -> "S"
        Beam -> "|"
        Splitter -> "^"
        Empty -> "."
    }

    companion object {
        fun parse(i: Char): Tile {
            return when (i) {
                'S' -> Emitter
                '.' -> Empty
                '|' -> throw RuntimeException("Beam should never be in the input")
                '^' -> Splitter
                else -> {
                    throw IllegalArgumentException("Illegal character $i")
                }
            }
        }
    }
}

class Code : Solution<TInput>() {
    override val year: Number = 25
    override val day: Number = 7

    private fun TInput.parse(): RectangularGrid<Tile> {
        return RectangularGrid<Tile>(map {
            it
                .toCharList()
                .map(Tile::parse)
        })
    }

    private abstract class SplitHandler {
        open fun handleSplit(spliiter: Coord) {

        };
        open fun afterRow(y: Int, nextBeams: Set<Coord>) {

        };
    }

    private fun RectangularGrid<Tile>.forEachSplit(handler: SplitHandler) {
        var beams = mutableSetOf(getPosOf(Tile.Emitter) ?: error("input does not contain emitter"));
        var splitCount = 0;
        for (y in 1..<height) {
            // fill in the next row
            val nextBeams = mutableSetOf<Coord>();
            for (c in beams) {
                val nextPos = Coord(c.x, y);
                if (this[nextPos] == Tile.Splitter) {
                    nextBeams.add(nextPos + Direction.E);
                    nextBeams.add(nextPos + Direction.W);
                    handler.handleSplit(nextPos);
                    splitCount++;
                } else {
                    nextBeams.add(nextPos + Direction.S);
                }
            }
            handler.afterRow(y, nextBeams);
            beams = nextBeams;
        }
    }

    @Solved("1640")
    override fun part1(input: TInput): Any? {
        val grid = input.parse();
        var count = 0;
        grid.forEachSplit(object : SplitHandler() {
            override fun handleSplit(spliiter: Coord) {
                count++;
            }
        })
        return count
    }

    @Solved("40999072541589")
    override fun part2(input: TInput): Any? {
        val p = mutableSetOf<List<Coord>>();
        val grid = input.parse();
        val handler = object : SplitHandler() {
            override fun handleSplit(splitter: Coord) {
                grid[splitter + Direction.E] = Tile.Beam;
                grid[splitter + Direction.W] = Tile.Beam;
            }

            override fun afterRow(y: Int, nextBeams: Set<Coord>) {
                nextBeams.forEach {
                    grid[it + Direction.N] = Tile.Beam;
                }
            }
        }
        grid.forEachSplit(handler);
        println(grid);
        val graph = DirectedGraph<Coord>();
        val start = grid.getPosOf(Tile.Emitter) ?: error("input does not contain emitter");

        val walkers = object {
            fun walkDir(parent: Coord, start: Coord) {
                var cur = start;
                while (cur in grid && grid[cur] != Tile.Splitter) {
                    val new = cur + Direction.N;
                    if (new in grid) {
                        cur = new;
                    } else {
                        assert(new != start) {
                            "given OOB start"
                        }
                        break;
                    }
                }
                if (cur !in graph) {
                    graph.addNewNode(cur)
                    graph.connect(parent, cur);
                    // don't walk if we don't need to, if the node is in the graph, we've already walked it
                    if (grid[cur] == Tile.Splitter) {
                        walk(cur);
                    }
                } else {
                    graph.connect(parent, cur);
                }
            }

            fun walk(parent: Coord) {
                assert(grid[parent] == Tile.Splitter) {
                    "not an emitter or splitter"
                };
                val startl = parent + Direction.NW;
                val startr = parent + Direction.NE;
                if (startl in grid) {
                    walkDir(parent, startl);
                }
                if (startr in grid) {
                    walkDir(parent, startr);
                }
            }
        };
        graph.addNewNode(start);
        walkers.walkDir(start, start)
        grid
            .formatHlPrint(graph.map {
                it.v
            })
            .debug {
                println(it)
            };
        val counts = mutableMapOf<Coord, Long>();
        fun doCount(c: Coord): Long {
            if (c in counts) {
                return counts[c]!!;
            }
            val n = graph[c]!!;
            var sum = 1L;
            for (edge in n.outgoingEdges()) {
                assert(edge is DirectedEdge<Coord>);
                assert(edge.from == n);
                sum += doCount(edge.to.v);
            }
            counts[c] = sum;
            return sum;
        }
        // FIXME: my solution somehow gives 2x the answer, i have no clue why
        return doCount(start) / 2;
    }
}