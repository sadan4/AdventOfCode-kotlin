package zip.sadan.solutions.y25.d9

import zip.sadan.util.input.UseFile
import zip.sadan.Solution
import zip.sadan.util.collections.list.uniquePairs
import zip.sadan.util.twoD.Coord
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

    @UseFile("input.txt")
    override fun part1(input: TInput): Any? {
        val (a, b) = input
            .parse()
            .uniquePairs()
            .maxBy {
                it.first.distanceTo(it.second).absoluteValue
            }
        println("a=$a, b=$b")
        return (a to b).count()
    }

    override fun part2(input: TInput): Any? {
        return ""
    }
}