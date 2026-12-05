package zip.sadan.util.math

import kotlin.math.absoluteValue
import kotlin.math.sign

fun countDigits(i: Long): Int {
    var cur = i / 10;
    var count = 1;

    while (cur != 0L) {
        count++;
        cur /= 10;
    }

    return count;
}

fun countDigits(i: Int): Int {
    var cur = i;
    var count = 1;

    while (cur != 0) {
        count++;
        cur /= 10;
    }

    return count;
}

fun pow(base: Long, exp: Long): Long {
    var result = 1L;
    var e = exp;
    while (e != 0L) {
        result *= base;
        --e;
    }
    return result;
}

fun pow(base: Long, exp: Int): Long {
    var result = 1L;
    var e = exp;
    while (e != 0) {
        result *= base;
        --e;
    }
    return result;
}

inline fun Long.mapDigits(f: (Long) -> Long): Long {
    var cur = this.absoluteValue;
    var new = 0L;
    var n = countDigits(cur);
    while (n > 0) {
        new *= 10;
        val d = cur / pow(10L, n - 1);
        new += f(d);
        cur %= pow(10L, n - 1);
        --n;
    }
    return new * sign;
}