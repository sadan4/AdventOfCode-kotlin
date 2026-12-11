package zip.sadan

import zip.sadan.solutions.y24.d1.Code
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.nanoseconds


fun runWithInstance(today: Solution<*>): Int {
    val warmupJit = System.getenv("WARMUP_JIT") ?: "";
    if (warmupJit == "1") {
        repeat(10) {
            try {
                today.runPart1();
            } catch (_: Exception) {
                // this bb intentionally left blank
            }
            try {
                today.runPart2()
            } catch (_: Exception) {
                // this bb intentionally left blank
            }
        }
    }
    val p1Ret: Pair<Long, Any?> = today.runPart1()
    val p2Ret: Pair<Long, Any?> = today.runPart2()
    println("Part 1 time: ${p1Ret.first.nanoseconds}")
    println("Part 1: \n${p1Ret.second ?: "null"}")
    println("Part 2 time: ${p2Ret.first.nanoseconds}")
    println("Part 2: \n${p2Ret.second ?: "null"}")
    var status = today.code;
    when (today.didPart1Fail) {
        "OK" -> println("Part 1 passed checks")
        "NOT_RUN" -> println("No checks for part 1")
        "ERR" -> println("Error checking part 1")
        else -> {
            status++;
            println("part 1 failed solution checks, ${today.didPart1Fail}")
        }
    }
    when (today.didPart2Fail) {
        "OK" -> println("Part 2 passed checks")
        "NOT_RUN" -> println("No checks for part 2")
        "ERR" -> println("Error checking part 2")
        else -> {
            status++;
            println("Part 2 failed solution checks, ${today.didPart2Fail}")
        }
    }
    return status
}

fun main() {
    val year = System.getProperty("YEAR")
    val day = System.getProperty("DAY")
    if (year == null || day == null) {
        throw RuntimeException("YEAR and DAY must be set. run this code with `pnpm solve -y YEAR -d DAY`")
    }
    println("Running year $year day $day")
    val today = Class
        .forName("zip.sadan.solutions.y$year.d$day.Code")
        .getDeclaredConstructor()
        .newInstance() as Solution<*>
    exitProcess(runWithInstance(today))
}
