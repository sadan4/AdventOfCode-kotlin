package zip.sadan.util.collections.graph

import zip.sadan.util.twoD.Coord

/** undirected graph laid out as a 4-connected rectangular grid with no gaps. */
class SquareUndirectedGraph<N> : UndirectedGraph<N>() {
    /**
     * the corners of the grid
     */
    fun corners(): List<Node<N>> {
        val corners = nodes.filter {
            it.relatedEdges.size == 2
        };
        check(corners.size == 4) {
            "not a square"
        }
        return corners;
    }

    /**
     * finds the coordinate of [goal] from the known coordinates in [points], distance is measured as 1 per edge.
     * every point must reach [goal].
     *
     * returns the first unique candidate without checking the remaining points!
     */
    fun triangulate(
        points: Map<Node<N>, Coord>,
        goal: Node<N>,
    ): Coord? {
        require(points.size >= 3) {
            "must have at least 3 points"
        }
        val distMap: IntArray = makeDistMap(goal)
        val it = points.iterator()
        val set = it
            .next()
            .run {
                val d = distMap[key.idx]
                LinkedHashSet
                    .newHashSet<Coord>(d * 4)
                    .apply {
                        for (c in value.withManhattanRadius(d)) {
                            add(c)
                        }
                    }
            }
        for ((node, coord) in it) {
            val d = distMap[node.idx]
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