package zip.sadan.solutions.y26.d12

import zip.sadan.Solution
import zip.sadan.util.collections.graph.Node
import zip.sadan.util.collections.graph.UndirectedGraph
import zip.sadan.util.collections.list.toCharList
import zip.sadan.util.input.UseFile
import zip.sadan.util.twoD.Coord
import zip.sadan.util.twoD.RectangularGrid
import zip.sadan.util.twoD.RectangularGrid.Companion.forEachWithCoord
import java.io.File
import java.util.IdentityHashMap
import kotlin.collections.filterKeys
import kotlin.collections.filterValues

private typealias TInput = String;
private typealias Grid<T> = RectangularGrid<T>;

private enum class Tile {
    Path, Wall, ;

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
            .split(Regex("""(\r?\n){3}"""))
            .forEach {
                val [idStr, templateStr, layoutStr] = it.split(Regex("""(\r?\n){2}"""));
                val [_, ids] = idStr.split('"');
                val id = ids[0];
                rawTemplates[id] = templateStr;
                val grid = Grid(
                    layoutStr
                        .split(Regex("""\r?\n"""))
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
                println(grid.formatHlPrint(graph.map { it.v }))
            }
        System.err.println(graphs['T']!!.toDotRepr());
        // resolve templates
        val templates: Map<Char, Grid<Grid<Tile>>> = rawTemplates.mapValues {
            Grid(
                it.value
                    .split(Regex("""\r?\n"""))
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
            grid.forEachWithCoord { coord, templateGrid ->
                fun scaleCoord(c: Coord): Coord =
                    Coord(c.x + templateGrid.width * coord.x, c.y + templateGrid.height * coord.y)

                val templateId = gridToId[templateGrid]!!;
                val templateGraph = graphs[templateId]!!;
                templateGraph
                    .asSequence()
                    .filter {
                        it.relatedEdges.size == 1
                    }
                    .forEach {
                        graph.addNewNode(scaleCoord(it.v))
                    }
            }
            grid.forEachWithCoord { coord, templateGrid ->
                fun scaleCoord(c: Coord): Coord =
                    Coord(c.x + templateGrid.width * coord.x, c.y + templateGrid.height * coord.y)

                val templateId = gridToId[templateGrid]!!;
                val templateGraph = graphs[templateId]!!;
                val templateEdgeNodes = templateGraph.filter {
                    it.relatedEdges.size == 1
                }
                for (n in templateEdgeNodes) {
                    val sc = scaleCoord(n.v)
                    graph.addNode(sc)
                    templateGraph.bfs(start = n) { cur, depth ->
                        if (cur.relatedEdges.size == 1) {
                            val curSC = scaleCoord(cur.v)
                            graph.addNode(curSC);
                            graph.connect(sc, curSC, weight = depth.toDouble());
                        }
                        null
                    }
                    for (n2 in sc.linearNeighbors()) {
                        if (n2 in graph) {
                            graph.connect(sc, n2);
                        }
                    }
                }
            }
            graph
        }
        for ([id, g] in mundaneGraphs) {
            val endX = run {
                val guh1 = templates[id]!!;
                guh1.width * guh1[Coord.ZERO].width
            } - 1;
            fun isEdgeCoord(c: Coord) = c.x == endX || c.y == endX || c.x == 0 || c.y == 0;
            val startCoords = g.filter {
                isEdgeCoord(it.v)
            }
            val dMap = HashMap<Node<Coord>, Map<Node<Coord>, Double>>();
            for (startCoord in startCoords) {
                dMap[startCoord] = g
                    .dijkstra(startCoord)
                    .filter {
                        it.key !== startCoord && isEdgeCoord(it.key.v) && it.value.isFinite()
                    }
            }
            run {
                val i = dMap.iterator();
                while (i.hasNext()) {
                    val v = i.next();
                    if (v.value.isEmpty()) {
                        i.remove();
                    }
                }
            }
            println(dMap);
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