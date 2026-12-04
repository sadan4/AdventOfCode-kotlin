package zip.sadan.util.collections.list

fun <T> MutableList<T>.padRightTo(len: Int, elet: T) = padRightTo(len) { elet }
fun <T> MutableList<T>.padRightTo(len: Int, fn: (Int) -> T) {
    while (size < len) {
        add(fn(size))
    }
}