package zip.sadan.util.math

import kotlin.math.absoluteValue
import kotlin.math.sign

fun countDigits(i: Long, radix: Int = 10): Int {
    var cur = i / radix;
    var count = 1;

    while (cur != 0L) {
        count++;
        cur /= radix;
    }

    return count;
}

fun countDigits(i: Int, radix: Int = 10): Int {
    var cur = i / radix;
    var count = 1;

    while (cur != 0) {
        count++;
        cur /= radix;
    }

    return count;
}


inline fun <T> Long.leftFoldDigits(init: T, radix: Int = 10, f: (T, Long) -> T): T {
    var cur = absoluteValue;
    var n = countDigits(cur, radix = radix)
    var r = init;
    while (n > 0) {
        val mask = pow(radix, --n);
        val d = cur / mask;
        r = f(r, d);
        cur %= mask;
    }
    return r;
}

inline fun <T> Int.leftFoldDigits(init: T, radix: Int = 10, f: (T, Int) -> T): T {
    var cur = absoluteValue;
    var n = countDigits(cur, radix = radix)
    var r = init;
    while (n > 0) {
        val mask = pow(radix, --n);
        val d = cur / mask;
        r = f(r, d);
        cur %= mask;
    }
    return r;
}

inline fun <T> Long.rightFoldDigits(init: T, f: (T, Long) -> T): T {
    TODO()
}

inline fun Long.mapDigits(f: (Long) -> Long): Long = leftFoldDigits(0L) { acc, cur ->
    acc * 10 + f(cur)
}

inline fun Int.mapDigits(f: (Int) -> Int): Int = leftFoldDigits(0) { acc, cur ->
    acc * 10 + f(cur)
}
