package zip.sadan.util.collections.graph

import zip.sadan.util.twoD.Coord

class SquareUndirectedGraph<N> : UndirectedGraph<N>() {
    fun corners(): List<Node<N>> {
        val corners = nodes.filter {
            it.relatedEdges.size == 2
        };
        check(corners.size == 4) {
            "not a square"
        }
        return corners;
    }
    fun triangulate(
        points: Map<Node<N>, Coord>,
        goal: Node<N>,
    ): Coord? {
        val sets = Array(points.size) {
            HashSet<Coord>()
        }
        val ds = points.map {
            it to bfs(it.key) { node, depth ->
                if (node === goal) {
                    depth
                } else {
                    null
                }
            }!!
        };
        for (i in ds.zip(sets)) {
            val coord = i.first.first.value;
            val d = i.first.second;
            val points = i.second;
            for (c in coord.withManhattanRadius(d)) {
                points += c
            }
        }
        val guh = sets.reduce<Set<Coord>, HashSet<Coord>> { acc, cur ->
            acc intersect cur
        };
        return if (guh.size == 1) {
            guh
                .iterator()
                .next()
        } else {
            null
        }
    }
}