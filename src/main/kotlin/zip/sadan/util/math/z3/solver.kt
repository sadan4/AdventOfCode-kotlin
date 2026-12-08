package zip.sadan.util.math.z3

inline fun z3(f: Z3Context.() -> Unit): Z3Context = Z3Context().apply(f)
