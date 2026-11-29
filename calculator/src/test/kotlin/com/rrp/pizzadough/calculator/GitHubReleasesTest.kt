package com.rrp.pizzadough.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

class GitHubReleasesTest {
    @Test
    fun parseLatestUsesTheReleasePageRatherThanAnAssetUrl() {
        val json = """
            {
              "tag_name": "v1.2.0",
              "html_url": "https://github.com/rocketpants8/pizzadough/releases/tag/v1.2.0",
              "assets": [
                {
                  "html_url": "https://github.com/rocketpants8/pizzadough/releases/download/v1.2.0/app.apk"
                }
              ]
            }
        """.trimIndent()

        assertEquals(
            PublishedRelease(
                tagName = "v1.2.0",
                pageUrl = "https://github.com/rocketpants8/pizzadough/releases/tag/v1.2.0",
            ),
            GitHubReleases.parseLatest(json),
        )
    }
}
