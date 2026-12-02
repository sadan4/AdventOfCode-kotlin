package zip.sadan.solutions.y25.d9

import zip.sadan.util.input.UseFile
import zip.sadan.Solution
import zip.sadan.util.collections.list.Fill
import zip.sadan.util.collections.list.addHead
import zip.sadan.util.collections.list.uniquePairs
import zip.sadan.util.debug.Solved
import zip.sadan.util.direction.Direction
import zip.sadan.util.twoD.Coord
import zip.sadan.util.twoD.RectangularGrid
import zip.sadan.util.twoD.normalizeForRect
import kotlin.math.absoluteValue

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
            val (tr, bl) = normalizeForRect(it.first, it.second);
            (tr to (bl + Direction.NE)).count()
        }

    //    @UseFile("./test1.txt")
    override fun part2(input: TInput): Any? {
        val coords = input.parse();
        val xs = coords
            .map(Coord::x)
            .sorted();
        val ys = coords
            .map(Coord::y)
            .sorted();
        // we can compress the grid to fit it into memory, as long as everything is still in the same place in relation to the real coords
        val compressed = coords.map {
            Coord(xs.binarySearch(it.x), ys.binarySearch(it.y))
        }
        val g = RectangularGrid(Fill(xs.size) {
            Fill(ys.size, 'X')
        });
        fun markLines(char: Char) {
            val guh = compressed
                .windowed(2)
                .toMutableList();
            guh.add(listOf(compressed.first(), compressed.last()))
            for ((p1, p2) in guh) {
                for (c in p1 lineTo p2) {
                    g[c] = char
                }
            }
        }
        markLines('$')
        for (c in g.edgeCoords()) {
            if (g[c] == '.' || g[c] == '$') {
                continue
            }
            for (c in g.contigiousLinear(c)) {
                g[c] = '.'
            }
        }
        markLines('X')

        System.err.println(g.formatHlPrint(compressed))
        return null
    }
}