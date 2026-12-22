package org.schabi.newpipe.player.helper

import org.junit.Assert.assertEquals
import org.junit.Test

class SponsorBlockTest {
    @Test
    fun `parse keeps only the requested video, sorted by start`() {
        val json = """
            [
              {"videoID": "other", "segments": [{"segment": [0, 99], "category": "sponsor"}]},
              {"videoID": "wanted", "segments": [
                {"segment": [60.5, 75.25], "category": "sponsor"},
                {"segment": [1, 4], "category": "interaction"}
              ]}
            ]
        """.trimIndent()

        assertEquals(
            listOf(SponsorBlock.Segment(1000, 4000), SponsorBlock.Segment(60500, 75250)),
            SponsorBlock.parse(json, "wanted")
        )
    }

    @Test
    fun `parse returns nothing for an unknown video`() {
        val json = """[{"videoID": "other", "segments": [{"segment": [0, 99]}]}]"""

        assertEquals(emptyList<SponsorBlock.Segment>(), SponsorBlock.parse(json, "wanted"))
    }
}
