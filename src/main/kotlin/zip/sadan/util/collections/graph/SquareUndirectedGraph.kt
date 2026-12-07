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
        distMap: Map<Node<N>, Int> = makeDistMap(goal)
    ): Coord? {
        require(points.size >= 3) {
            "must have at least 3 points"
        }
        val it = points.iterator()
        val set = it
            .next()
            .run {
                val d = distMap[key]!!;
                LinkedHashSet
                    .newHashSet<Coord>(d * 4)
                    .apply {
                        for (c in value.withManhattanRadius(d)) {
                            add(c)
                        }
                    }
            }
        for ((node, coord) in it) {
            val d = distMap[node]!!;
            set.retainAll {
                it.manhattanDistanceTo(coord) == d
            }
            when (set.size) {
                0 -> return null
                1 -> return set
                    .iterator()
                    .next()
            }
        }
        check(set.size != 1)
        return null;
    }
}