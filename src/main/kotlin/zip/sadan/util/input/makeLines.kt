package zip.sadan.util.input

/**
 * split [x] by lines, dropping blank lines at the end
 */
fun makeLines(x: String): List<String> = x
    .split("\n")
    .dropLastWhile {
        it.isEmpty()
    }