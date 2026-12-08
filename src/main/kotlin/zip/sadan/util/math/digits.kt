package zip.sadan.util.math

import kotlin.math.absoluteValue
import kotlin.math.sign

/**
 * returns the number of digits in this number when converted to text with [radix].
 *
 * 0 and 1 both have one digit
 */
fun countDigits(i: Long, radix: Int = 10): Int {
    var cur = i / radix;
    var count = 1;

    while (cur != 0L) {
        count++;
        cur /= radix;
    }

    return count;
}

/**
 * returns the number of digits in this number when converted to text with [radix].
 *
 * 0 and 1 both have one digit
 */
fun countDigits(i: Int, radix: Int = 10): Int {
    var cur = i / radix;
    var count = 1;

    while (cur != 0) {
        count++;
        cur /= radix;
    }

    return count;
}


/**
 * folds over the digits of this number in [radix]
 *
 * the sign is ignored:`-123` folds the same as `123`. 0 folds a single `0` digit
 */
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

/**
 * folds over the digits of this number in [radix]
 *
 * the sign is ignored:`-123` folds the same as `123`. 0 folds a single `0` digit
 */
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

/**
 * makes a new number by replacing each digit (base-10) `d` with `f(d)`
 *
 * the sign is dropped: `123` maps the same as `-123`. if [f] returns a value outside `0..9`, the behaviour is undefined
 */
inline fun Long.mapDigits(f: (Long) -> Long): Long = leftFoldDigits(0L) { acc, cur ->
    acc * 10 + f(cur)
}

/**
 * makes a new number by replacing each digit (base-10) `d` with `f(d)`
 *
 * the sign is dropped: `123` maps the same as `-123`. if [f] returns a value outside `0..9`, the behaviour is undefined
 */
inline fun Int.mapDigits(f: (Int) -> Int): Int = leftFoldDigits(0) { acc, cur ->
    acc * 10 + f(cur)
}
