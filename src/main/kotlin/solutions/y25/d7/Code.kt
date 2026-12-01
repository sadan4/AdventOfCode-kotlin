package zip.sadan.solutions.y25.d7

import util.input.UseFile
import zip.sadan.Solution
import zip.sadan.util.collections.list.toCharList
import zip.sadan.util.debug.Solved
import zip.sadan.util.direction.Direction
import zip.sadan.util.twoD.Coord
import zip.sadan.util.twoD.RectangularGrid
import java.io.File
import kotlin.streams.toList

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

    @UseFile("text1.txt")
    @Solved("40") // the test input is 40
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
        return null;
    }
}