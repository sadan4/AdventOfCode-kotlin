package zip.sadan

import org.junit.jupiter.api.DynamicContainer
import org.junit.jupiter.api.DynamicNode
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory
import zip.sadan.util.debug.Solved
import java.io.File
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.functions
import kotlin.test.assertEquals
import kotlin.test.fail

class SolutionsTest {
    private val solutionsDir = File("src/main/kotlin/zip/sadan/solutions")
    private val yearRegex = Regex("""y(\d+)""")
    private val dayRegex = Regex("""d(\d+)""")

    private data class Day(val year: Int, val day: Int) {
        val className = "zip.sadan.solutions.y$year.d$day.Code"
        fun newInstance(): Solution<*> =
            Class
                .forName(className)
                .getDeclaredConstructor()
                .newInstance() as Solution<*>
    }

    private fun findDays(): List<Day> = solutionsDir
        .listFiles { f -> f.isDirectory }
        .orEmpty()
        .mapNotNull { yearDir ->
            val year = yearRegex.matchEntire(yearDir.name)?.groupValues
                ?.get(1)
                ?.toInt() ?: return@mapNotNull null
            yearDir to year
        }
        .flatMap { [yearDir, year] ->
            yearDir
                .listFiles { f -> f.isDirectory && File(f, "Code.kt").isFile }
                .orEmpty()
                .mapNotNull { dayDir ->
                    dayRegex.matchEntire(dayDir.name)?.groupValues
                        ?.get(1)
                        ?.toInt()
                        ?.let { Day(year, it) }
                }
        }
        .sortedWith(compareBy({ it.year }, { it.day }))

    private fun solvedAnswer(solution: Solution<*>, part: String): String? = solution::class
        .functions
        .find { it.name == part }
        ?.findAnnotation<Solved>()
        ?.answer

    private fun partTest(day: Day, part: Int, expected: String): DynamicTest =
        DynamicTest.dynamicTest("part $part") {
            val solution = day.newInstance()
            val [_, result] = if (part == 1) solution.runPart1() else solution.runPart2()
            if (solution.code != 0) {
                fail("y${day.year} d${day.day} part $part threw:\n$result")
            }
            assertEquals(expected, result?.toString(), "y${day.year} d${day.day} part $part")
        }

    @TestFactory
    fun `solved solutions work`(): List<DynamicNode> = findDays().mapNotNull { day ->
        val code = try {
            day.newInstance()
        } catch (e: ClassNotFoundException) {
            return@mapNotNull null
        }
        val tests = listOfNotNull(
            solvedAnswer(code, "part1")?.let { partTest(day, 1, it) },
            solvedAnswer(code, "part2")?.let { partTest(day, 2, it) },
        )
        if (tests.isEmpty()) null
        else DynamicContainer.dynamicContainer("y${day.year} d${day.day}", tests)
    }
}
