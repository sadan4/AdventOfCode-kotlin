package zip.sadan.util.math.z3

inline fun <R> z3(f: Z3Context.() -> R): R = Z3Context().use {
    f(it)
}
