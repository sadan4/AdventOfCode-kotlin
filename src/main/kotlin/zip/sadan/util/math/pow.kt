package zip.sadan.util.math

// https://en.wikipedia.org/wiki/Exponentiation_by_squaring
// https://stackoverflow.com/a/101613

/**
 * raise [base] to [exp]
 */
fun pow(base: Long, exp: Int): Long {
    var b = base;
    var result = 1L;
    var e = exp;
    while (true) {
        if (exp and 1 != 0) {
            result *= b;
        }
        e = e shr 1;
        if (e == 0) {
            break
        }
        b *= b;
    }
    return result;
}

/**
 * raise [base] to [exp]
 */
fun pow(base: Int, exp: Int): Int {
    var b = base;
    var result = 1;
    var e = exp;
    while (true) {
        if (e and 1 != 0) {
            result *= b;
        }
        e = e shr 1;
        if (e == 0) {
            break
        }
        b *= b;
    }
    return result;
}
