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
import zip.sadan.util.twoD.normalizeForRect

private typealias TInput = List<String>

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
        val (tr, bl) = normalizeForRect(first, second);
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
        // we can compress the grid to fit it into memory, as long as everything is still in the same place in relation to the real coords
        val compressedCoords = coords.map {
            Coord(xs.binarySearch(it.x), ys.binarySearch(it.y))
        }
        val g = RectangularGrid(Fill(xs.size) {
            Fill(ys.size, 'X')
        });
        fun markLines(char: Char) {
            val coords = compressedCoords
                .windowed(2)
                .toMutableList();
            coords.add(listOf(compressedCoords.first(), compressedCoords.last()))
            for ((p1, p2) in coords) {
                for (c in p1 lineTo p2) {
                    g[c] = char
                }
            }
        }
        // we flood the grid with `X` as an initial value, set up `$` as a barrier
        markLines('$')
        // because all the coords must form a closed circle, we can go around the edge to mark all the exterior points
        // worst case senario, it fills the entire grid and we mark nothing
        for (c in g.edgeCoords()) {
            // we don't need to re-flood
            if (g[c] == '.' || g[c] == '$') {
                continue
            }
            for (c in g.contigiousLinear(c)) {
                g[c] = '.'
            }
        }
        // make the lines `X` now so they are the same as the interior
        markLines('X')

        var max = Long.MIN_VALUE
        var maxPair = Pair(Coord.ZERO, Coord.ZERO);
        compressedCoords
            .uniquePairs()
            .toList()
            .forEach { p ->
                val rect = p.mkRect();
                // we have over 100 000 pairs to go through, we can't afford to do them all
                if (rect.count() < max) {
                    return@forEach
                }
                // because we have compressed the coords, we can afford to do a manual check
                if (rect.any {
                        g[it] == '.'
                    }) {
                    return@forEach
                }
                max = rect.count()
                maxPair = p
            }
        return maxPair
            .map {
                // re-map back to the original coords
                Coord(xs[it.x], ys[it.y])
            }
            .mkRect()
            .count()
    }
}