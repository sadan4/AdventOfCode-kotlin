package zip.sadan.solutions.y25.d5

import util.input.UseFile
import zip.sadan.Solution
import zip.sadan.util.debug.Solved
import java.io.File
import java.util.TreeMap

private typealias TInput = String

data class Thing(val freshRanges: List<LongRange>, val ids: List<Long>)
enum class Status {
    Fresh,
    Spoiled;
}

class Code : Solution<TInput>() {
    override val year: Number = 25
    override val day: Number = 5

    private fun String.parse(): Thing {
        val (ranges, ids) = split("\n\n");
        return Thing(
            freshRanges = ranges
                .lines()
                .map {
                    val (from, to) = it.split("-");
                    from.toLong()..to.toLong()
                },
            ids = ids
                .lines()
                .filter {
                    it.isNotBlank()
                }
                .map(String::toLong)
        );
    }

    @UseFile("test2.txt")
    @Solved("848") // for test2.txt
    override fun part1(input: TInput): Any? {
        val map = TreeMap<Long, Status>();
        val i = input.parse();
        for (r in i.freshRanges) {
            val f = r.first;
            val fe = map.floorEntry(f);
            // no need to add the extra entry
            if (fe == null || fe.value != Status.Fresh) {
                map[f] = Status.Fresh;
            }
            var cur = r.endInclusive;
            // remove all entries within this current range
            while (true) {
                cur = (map.floorEntry(cur) ?: break).key;
                if (cur <= f) {
                    break;
                }
                assert(map.remove(cur) != null);
            }
            val ce = map.ceilingEntry(r.endExclusive);
            // if the next entry is Spoiled, we would be shortening the spoiled range, but we need to be within ANY range, not all ranges
            if (ce == null || ce.value != Status.Spoiled) {
                map[r.endExclusive] = Status.Spoiled;
            }
        }
        fun getStatus(id: Long): Status = map.floorEntry(id)?.value ?: Status.Spoiled;
        return i.ids.count {
            getStatus(it) == Status.Fresh
        }
    }
    // test2: 334714395325710
    override fun part2(input: TInput): Any? {
        return ""
    }
}