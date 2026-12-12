package com.hushkeyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class GraphemeDeleteTest {

    @Test fun `empty text deletes nothing`() = assertEquals(0, GraphemeDelete.lastClusterLength(""))

    @Test fun `plain letter is one char`() = assertEquals(1, GraphemeDelete.lastClusterLength("hello"))

    @Test fun `surrogate pair emoji is two chars`() = assertEquals(2, GraphemeDelete.lastClusterLength("hi 😀"))

    @Test fun `heart with variation selector is deleted whole`() =
        assertEquals("❤️".length, GraphemeDelete.lastClusterLength("love ❤️"))

    @Test fun `skin tone emoji is deleted whole`() =
        assertEquals("👍🏽".length, GraphemeDelete.lastClusterLength("ok 👍🏽"))

    @Test fun `flag is deleted whole`() =
        assertEquals("🇮🇹".length, GraphemeDelete.lastClusterLength("ciao 🇮🇹"))

    @Test fun `ZWJ family is deleted whole`() =
        assertEquals("👨‍👩‍👧".length, GraphemeDelete.lastClusterLength("x👨‍👩‍👧"))

    @Test fun `only the last of two emoji is deleted`() =
        assertEquals(2, GraphemeDelete.lastClusterLength("😀😃"))
}
