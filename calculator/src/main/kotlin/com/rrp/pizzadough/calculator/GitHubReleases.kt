package com.rrp.pizzadough.calculator

import org.json.JSONException
import org.json.JSONObject

object GitHubReleases {
    fun parseLatest(json: String): PublishedRelease {
        val release = JSONObject(json)
        return PublishedRelease(
            tagName = release.getString("tag_name"),
            pageUrl = release.getString("html_url"),
        )
    }

    fun parseLatestOrNull(json: String): PublishedRelease? =
        try {
            parseLatest(json)
        } catch (_: JSONException) {
            null
        }
}
