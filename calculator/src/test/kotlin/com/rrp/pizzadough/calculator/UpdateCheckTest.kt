package com.rrp.pizzadough.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdateCheckTest {
    @Test
    fun sameVersionIsUpToDate() {
        val outcome = UpdateCheck.interpret("1.0", release("v1.0"))

        assertEquals("You're running the latest version (1.0).", outcome.message)
        assertNull(outcome.pageUrl)
        assertEquals(UpdateCheckOutcome.UpToDate("1.0"), outcome)
    }

    @Test
    fun newerInstalledBuildIsAheadOfTheRelease() {
        val outcome = UpdateCheck.interpret("1.2", release("v1.0"))

        assertEquals(
            "You're running 1.2, which is newer than the latest release (1.0).",
            outcome.message,
        )
        assertNull(outcome.pageUrl)
    }

    @Test
    fun olderInstalledBuildOffersTheReleasePage() {
        val outcome = UpdateCheck.interpret("1.0", release("v1.1"))

        assertEquals("Version 1.1 is available. You're running 1.0.", outcome.message)
        assertEquals(
            "https://github.com/rocketpants8/pizzadough/releases/tag/v1.1",
            outcome.pageUrl,
        )
    }

    @Test
    fun nonNumericReleaseIsReportedAsIncomparable() {
        val outcome = UpdateCheck.interpret("1.0", release("nightly"))

        assertEquals(
            "Couldn't compare this version (1.0) with the latest release (nightly).",
            outcome.message,
        )
        assertNull(outcome.pageUrl)
    }

    private fun release(tag: String) = PublishedRelease(
        tagName = tag,
        pageUrl = "https://github.com/rocketpants8/pizzadough/releases/tag/$tag",
    )
}
