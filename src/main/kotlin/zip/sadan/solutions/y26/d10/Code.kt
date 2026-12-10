package zip.sadan.solutions.y26.d10

import zip.sadan.Solution
import zip.sadan.util.collections.graph.UndirectedGraph
import zip.sadan.util.collections.iterator.product
import zip.sadan.util.collections.list.toCharList
import zip.sadan.util.debug.Solved
import zip.sadan.util.direction.Linear
import zip.sadan.util.input.UseFile
import zip.sadan.util.input.makeLines
import zip.sadan.util.twoD.Coord
import zip.sadan.util.twoD.RectangularGrid
import java.io.File
import kotlin.math.absoluteValue
import kotlin.math.sign
import kotlin.to

private typealias TInput = String

private enum class Tile {
    Crystal,
    Robot,
    Path,
    Shelter,
    ;

    override fun toString(): String = when (this) {
        Crystal -> "#"
        Robot -> "@"
        Path -> "."
        Shelter -> "S"
    }

    companion object {
        fun parse(c: Char): Tile = when (c) {
            '#' -> Crystal
            '@' -> Robot
            '.' -> Path
            'S' -> Shelter
            else -> error("invalid char: $c")
        }
    }
}

private typealias Grid = RectangularGrid<Tile>;

private fun Grid.buildGraph(start: Coord): UndirectedGraph<Coord> {
    val g = UndirectedGraph<Coord>();
    val coords = flood(start) {
        it != Tile.Crystal
    }
    coords.forEach(g::addNewNode);
    for (c in coords) {
        for ([_, n] in c.linearNeighborsWithDir()) {
            if (n in g) {
                g.connect(c, n)
            }
        }
    }
    return g;
}

private fun Grid.buildGraphs(): List<UndirectedGraph<Coord>> = allCoords()
    .mapNotNull {
        if (this[it] == Tile.Robot) {
            buildGraph(it)
        } else {
            null
        }
    }
    .toList()

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 10

    private fun TInput.parse(): List<Grid> = split("\n\n")
        .map(::makeLines)
        .map {
            Grid(it.map {
                it
                    .toCharList()
                    .map(Tile::parse)
            })
        }

    @Solved("53973319680")
    override fun part1(input: TInput): Any? {
        return input
            .parse()
            .asSequence()
            .map { grid ->
                grid
                    .buildGraphs()
                    .sumOf { graph ->
                        // graph.reduce { a, b, c ->
                        //     (a.v.x == b.v.x && b.v.x == c.v.x)
                        //         || (a.v.y == b.v.y && b.v.y == c.v.y)
                        // }
                        val start = graph.first {
                            grid[it.v] == Tile.Robot
                        }
                        // val end = graph.first {
                        //     grid[it.v] == Tile.Shelter
                        // }
                        // val posMap = graph.dijkstra(start);
                        // val r = posMap[end]!!;
                        // r.toLong()
                        graph.bfs(start) { node, depth ->
                            if (grid[node.v] == Tile.Shelter) {
                                depth
                            } else {
                                null
                            }
                        }!!.toLong()
                    }
            }
            .product()
    }

    override fun part2(input: TInput): Any? {
        return ""
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}