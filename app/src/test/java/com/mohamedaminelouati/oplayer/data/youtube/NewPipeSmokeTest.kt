package com.mohamedaminelouati.oplayer.data.youtube

import org.junit.Assert.assertTrue
import org.junit.Test

class NewPipeSmokeTest {

    @Test
    fun resolvesKnownVideo() {
        val result = NewPipeResolver.resolve("n61ULEU7CO0", audioOnly = false)
        assertTrue(
            "resultado: $result",
            result is StreamResult.Success || result is StreamResult.Merged,
        )
    }
}
