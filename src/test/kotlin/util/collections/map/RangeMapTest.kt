package zip.sadan.util.collections.map

import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.equals.shouldEqual

class RangeMapTest : FreeSpec({
    "from array" {
        val map = RangeMap<Int, String>();
        map.insert(0..<100, "hello");
        map.insert(200..<300, "world");
        map shouldEqual RangeMap(listOf(1..<100 to "hello", 200..<300 to "world"))
    }
    "new same value immediately following stored" {
        val map = RangeMap<Int, Boolean>();
        // 0 1 2 3 4 5 6 7 8 9
        // ◌ ●---◌ ◌ ◌ ◌ ◌ ◌ ◌
        map.insert(1..<3, false);
        // 0 1 2 3 4 5 6 7 8 9
        // ◌ ◌ ◌ ●---◌ ◌ ◌ ◌ ◌
        map.insert(3..<5, false);
        // 0 1 2 3 4 5 6 7 8 9
        // ◌ ●-------◌ ◌ ◌ ◌ ◌
        map shouldEqual RangeMap(listOf(1..<5 to false));
    }
})
