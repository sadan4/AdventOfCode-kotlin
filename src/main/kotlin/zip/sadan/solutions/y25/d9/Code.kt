package zip.sadan.solutions.y25.d9

import zip.sadan.Solution
import zip.sadan.util.collections.list.Fill
import zip.sadan.util.collections.list.uniquePairs
import zip.sadan.util.collections.pair.map
import zip.sadan.util.debug.Solved
import zip.sadan.util.direction.Direction
import zip.sadan.util.twoD.CIterator
import zip.sadan.util.twoD.Coord
import zip.sadan.util.twoD.RectangularGrid

private typealias TInput = List<String>

private enum class Tile {
    Inner,
    Outer,
    Line;
}

class Code : Solution<TInput>() {
    override val year: Number = 25
    override val day: Number = 9

    private fun TInput.parse() = map {
        val (x, y) = it
            .split(",")
            .map(String::toInt)
        Coord(x, y)
    }

    @Solved("4767418746")
    override fun part1(input: TInput) = input
        .parse()
        .uniquePairs()
        .maxOf {
            it
                .mkRect()
                .count()
        }

    private fun Pair<Coord, Coord>.mkRect(): CIterator {
        val (tr, bl) = Coord.normalizeForRect(first, second);
        return tr to (bl + Direction.NE)
    }

    @Solved("1461987144")
    override fun part2(input: TInput): Any? {
        val coords = input.parse();
        val xs = coords
            .map(Coord::x)
            .sorted();
        val ys = coords
            .map(Coord::y)
            .sorted();
        fun Coord.compress() = Coord(xs.binarySearch(x), ys.binarySearch(y))
        fun Coord.decompress() = Coord(xs[x], ys[y])
        // we can compress the grid to fit it into memory, as long as everything is still in the same place in relation to the real coords
        val compressedCoords = coords.map(Coord::compress)
        val g = RectangularGrid(Fill(xs.size) {
            Fill(ys.size, Tile.Inner)
        });
        // we flood the grid with `X` as an initial value, set up `$` as a barrier
        run {
            val coords = compressedCoords
                .windowed(2)
                .toMutableList();
            coords.add(listOf(compressedCoords.first(), compressedCoords.last()))
            for ((p1, p2) in coords) {
                for (c in p1 lineTo p2) {
                    g[c] = Tile.Line
                }
            }
        }
        // because all the coords must form a closed circle, we can go around the edge to mark all the exterior points
        // worst case senario, it fills the entire grid and we mark nothing
        for (c in g.edgeCoords()) {
            // we don't need to re-flood
            if (g[c] != Tile.Inner) {
                continue
            }
            for (c in g.flood(c)) {
                g[c] = Tile.Outer
            }
        }

        return compressedCoords
            .uniquePairs()
            .map {
                it to it
                    .map(Coord::decompress)
                    .mkRect()
                    .count()
            }
            .sortedByDescending {
                it.second
            }
            .first {
                // because we have compressed the coords, we can afford to do a manual check
                it.first
                    .mkRect()
                    .none {
                        g[it] == Tile.Outer
                    }
            }
            .second
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}