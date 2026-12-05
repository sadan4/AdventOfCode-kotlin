package zip.sadan.util.collections.map

import kotlin.test.Ignore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private fun IntRangeMap<String>.render(origin: Int, len: Int): String =
    (0 until len)
        .map { this[origin + it]?.single() ?: '.' }
        .joinToString("")

private fun IntRangeMap<String>.assertLayout(origin: Int, layout: String) {
    val actual = render(origin, layout.length)
    assertEquals(layout, actual, "layout starting at key $origin")
}

private fun IntRangeMap<String>.entries(): List<String> =
    iterator()
        .map { (rng, v) -> "${rng.start}..<${rng.endExclusive}=$v" }
        .toList()

class IntRangeMapTest {
    @Test
    fun `iterator yields ranges in order`() {
        assertEquals(emptyList(), IntRangeMap<String>().entries(), "empty map")

        IntRangeMap<String>().apply {
            this[3..5] = "a";
            assertEquals(listOf("3..<6=a"), entries(), "single range")
        }

        // adjacent ranges share a boundary key
        IntRangeMap<String>().apply {
            this[5..9] = "b";
            this[2..4] = "a";
            assertEquals(listOf("2..<5=a", "5..<10=b"), entries(), "adjacent ranges")
        }

        // split one range into three
        IntRangeMap<String>().apply {
            this[0..9] = "a";
            this[3..5] = "b";
            assertEquals(listOf("0..<3=a", "3..<6=b", "6..<10=a"), entries(), "split range")
        }

        // overwritten ranges disappear
        IntRangeMap<String>().apply {
            this[2..3] = "a";
            this[6..7] = "b";
            this[1..9] = "c";
            assertEquals(listOf("1..<10=c"), entries(), "overwritten ranges")
        }

        // gaps between ranges are skipped
        //   key:  0123456789
        //   a:      aa
        //   b:          bb
        IntRangeMap<String>().apply {
            this[2..3] = "a";
            this[6..7] = "b";
            assertEquals(listOf("2..<4=a", "6..<8=b"), entries(), "ranges with gap")
        }
    }

    @Test
    fun `equal values merge when the new range ends inside an existing range`() {
        // gaps between ranges are skipped
        //   key:  0123456789
        //   a:      aa
        //   a:        aa
        //   a:          aa
        IntRangeMap<String>().apply {
            this[2..3] = "a";
            this[4..5] = "a";
            this[6..7] = "a";
            assertEquals(listOf("2..<8=a"), entries(), "merged ranges");
        }
        // gaps between ranges are skipped
        //   key:  0123456789
        //   a:      aa
        //   a:          aa
        //   a:        aa
        IntRangeMap<String>().apply {
            this[2..3] = "a";
            this[6..7] = "a";
            this[4..5] = "a";
            assertEquals(listOf("2..<8=a"), entries(), "merged ranges");
        }
        //   key:  0123456789
        //   a:    aaaaaaaaaa
        //   a:       aa
        //   =     aaaaaaaaaa  (one range)
        IntRangeMap<String>().apply {
            this[0..9] = "a";
            this[3..4] = "a";
            assertEquals(listOf("0..<10=a"), entries(), "same value inside");
        }

        //   key:  0123456789
        //   a:        aaaaaa
        //   a:       aaa
        //   =        aaaaaaa  (one range)
        IntRangeMap<String>().apply {
            this[4..9] = "a";
            this[3..5] = "a";
            assertEquals(listOf("3..<10=a"), entries(), "same value overlapping start");
        }

        //   key:  0123456789
        //   a:     aa
        //   a:            aa
        //   a:      aaaaaaa
        //   =      aaaaaaaaa  (one range)
        IntRangeMap<String>().apply {
            this[1..2] = "a";
            this[8..9] = "a";
            this[2..8] = "a";
            assertEquals(listOf("1..<10=a"), entries(), "same value bridging ranges");
        }
    }

    @Test
    fun `string repr`() {
        IntRangeMap<String>().apply {
            this[3..5] = "a";
            this[5..9] = "b";
            this[1000..2000] = "b";
            this[1000000..34891238] = "c";
            val repr = toString();
            assertEquals("RangeMap(3..<5 -> a, 5..<10 -> b, 1000..<2001 -> b, 1000000..<34891239 -> c)", repr, "")
        }
    }

    @Test
    fun `basic lookup works`() {
        val rng = 3..5;
        val v = "foobar";
        val map = IntRangeMap<String>();
        map[rng] = v;
        for (i in rng) {
            assert(map[i] == v) {
                "map[$i] = $v"
            }
        }
        assert(map[2] == null);
        assert(map[6] == null);
    }

    @Test
    fun `overwriting ranges`() {
        //   key:  0123456789
        //   a:      aaaa
        //   b:      bbbb
        //   =     ..bbbb....
        IntRangeMap<String>().apply {
            this[2..5] = "a";
            this[2..5] = "b";
            assertLayout(0, "..bbbb....");
        }

        //   key:  0123456789ab
        //   a:      aa
        //   b:          bb
        //   c:     ccccccccc
        //   =     .ccccccccc..
        IntRangeMap<String>().apply {
            this[2..3] = "a";
            this[6..7] = "b";
            assertLayout(0, "..aa..bb....");
            this[1..9] = "c";
            assertLayout(0, ".ccccccccc..");
        }

        //   key:  0123456789ab
        //   a:        aaaaa
        //   b:      bbbb
        //   =     ..bbbbaaa...
        IntRangeMap<String>().apply {
            this[4..8] = "a";
            this[2..5] = "b";
            assertLayout(0, "..bbbbaaa...");
        }

        //   key:  0123456789ab
        //   a:      aaaaa
        //   b:         bbbbb
        //   =     ..aaabbbbb..
        IntRangeMap<String>().apply {
            this[2..6] = "a";
            this[5..9] = "b";
            assertLayout(0, "..aaabbbbb..");
        }

        //   key:  0123456789ab
        //   a:     aaaa
        //   b:           bbbb
        //   c:       ccccc
        //   =     .aacccccbbb.
        IntRangeMap<String>().apply {
            this[1..4] = "a";
            this[7..10] = "b";
            this[3..7] = "c";
            assertLayout(0, ".aacccccbbb.");
        }
    }

    @Test
    fun `inserting into middle of existing range`() {
        // split one range into three
        //   key:  0123456789ab
        //   a:    aaaaaaaaaa
        //   b:       bbb
        //   =     aaabbbaaaa..
        IntRangeMap<String>().apply {
            this[0..9] = "a";
            this[3..5] = "b";
            assertLayout(0, "aaabbbaaaa..");
        }

        // nest twice
        //   key:  0123456789ab
        //   a:    aaaaaaaaaa
        //   b:       bbb
        //   c:        c
        //   =     aaabcbaaaa..
        IntRangeMap<String>().apply {
            this[0..9] = "a";
            this[3..5] = "b";
            this[4..4] = "c";
            assertLayout(0, "aaabcbaaaa..");
        }

        // single key hole
        //   key:  0123456789ab
        //   a:    aaaaaaaaaa
        //   b:         b
        //   =     aaaaabaaaa..
        IntRangeMap<String>().apply {
            this[0..9] = "a";
            this[5..5] = "b";
            assertLayout(0, "aaaaabaaaa..");
        }
    }

    @Test
    fun `inserting at the edge of existing range`() {
        //   key:  0123456789ab
        //   a:      aaaaaaaa
        //   b:      bbb
        //   =     ..bbbaaaaa..
        IntRangeMap<String>().apply {
            this[2..9] = "a";
            this[2..4] = "b";
            assertLayout(0, "..bbbaaaaa..");
        }

        //   key:  0123456789ab
        //   a:      aaaaaaaa
        //   b:           bbb
        //   =     ..aaaaabbb..
        IntRangeMap<String>().apply {
            this[2..9] = "a";
            this[7..9] = "b";
            assertLayout(0, "..aaaaabbb..");
        }

        //   key:  0123456789ab
        //   a:         aaaaa
        //   b:      bbb
        //   =     ..bbbaaaaa..
        IntRangeMap<String>().apply {
            this[5..9] = "a";
            this[2..4] = "b";
            assertLayout(0, "..bbbaaaaa..");
        }

        //   key:  0123456789ab
        //   a:      aaa
        //   b:         bbbbb
        //   =     ..aaabbbbb..
        IntRangeMap<String>().apply {
            this[2..4] = "a";
            this[5..9] = "b";
            assertLayout(0, "..aaabbbbb..");
        }

        //   key:  0123456789ab
        //   a:     aa
        //   c:          cc
        //   b:       bbb
        //   =     .aabbbcc....
        IntRangeMap<String>().apply {
            this[1..2] = "a";
            this[6..7] = "c";
            this[3..5] = "b";
            assertLayout(0, ".aabbbcc....");
        }
    }
}
