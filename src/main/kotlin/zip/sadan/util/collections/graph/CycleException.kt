package zip.sadan.util.collections.graph

class CycleException private constructor(msg: String) : Exception(msg) {
    var a: Node<*>? = null
        private set
    var b: Node<*>? = null
        private set

    constructor() : this("DirectedGraph has a cycle")
    constructor(a: Node<*>, b: Node<*>) : this("DirectedGraph has a cycle between $a and $b") {
        this.a = a
        this.b = b
    }
}