package zip.sadan.solutions.y26.d12

import zip.sadan.Solution
import zip.sadan.util.collections.graph.UndirectedGraph
import zip.sadan.util.collections.list.toCharList
import zip.sadan.util.input.UseFile
import zip.sadan.util.twoD.Coord
import zip.sadan.util.twoD.RectangularGrid
import java.io.File
import java.util.IdentityHashMap

private typealias TInput = String;
private typealias Grid<T> = RectangularGrid<T>;

private enum class Tile {
    Path,
    Wall,
    ;

    override fun toString(): String = when (this) {
        Path -> "."
        Wall -> "#"
    }

    companion object {
        fun parse(c: Char): Tile = when (c) {
            '#' -> Wall
            '.' -> Path
            else -> error("invalid char: $c")
        }
    }
}

class Code : Solution<TInput>() {
    override val year: Number = 26
    override val day: Number = 12

    @UseFile("test1.txt")
    override fun part1(input: TInput): Any? {
        val layouts = HashMap<Char, Grid<Tile>>()
        val gridToId = IdentityHashMap<Grid<Tile>, Char>();
        val graphs = HashMap<Char, UndirectedGraph<Coord>>();
        val rawTemplates = LinkedHashMap<Char, String>();
        input
            .split("\n\n\n")
            .forEach {
                val [idStr, templateStr, layoutStr] = it.split("\n\n");
                val [_, ids] = idStr.split('"');
                val id = ids[0];
                rawTemplates[id] = templateStr;
                val grid= Grid(
                    layoutStr
                        .split("\n")
                        .map {
                            it
                                .toCharList()
                                .map(Tile::parse)
                        });
                layouts[id] = grid;
                gridToId[grid] = id;
                val graph = UndirectedGraph<Coord>();
                for (c in grid.edgeCoords()) {
                    if (c in graph) {
                        continue;
                    }
                    val v = grid[c];
                    if (v != Tile.Path) {
                        continue;
                    }
                    val reachable = grid.flood(c) {
                        it == Tile.Path
                    }
                    for (c in reachable) {
                        graph.addNewNode(c);
                        for (n in c.linearNeighbors()) {
                            if (n in graph) {
                                graph.connect(c, n);
                            }
                        }
                    }
                }
                graphs[id] = graph
                graph.ensureIndexed()
                println("===")
                println(grid.formatHlPrint(graph.map{it.v}))
            }
        System.err.println(graphs['T']!!.toDotRepr());
        // resolve templates
        val templates: Map<Char, Grid<Grid<Tile>>> = rawTemplates.mapValues {
            Grid(
                it.value
                    .split('\n')
                    .map {
                        it
                            .toCharList()
                            .map {
                                layouts[it]!!
                            }
                    })
        }
        val mundaneGraphs = templates.mapValues { [id, grid] ->
            val graph = UndirectedGraph<Coord>();

        }
        return ""
    }

    override fun part2(input: TInput): Any? {
        return ""
    }
}

private fun main() {
    zip.sadan.runWithInstance(Code())
}