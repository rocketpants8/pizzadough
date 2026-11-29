package com.rrp.pizzadough

import com.rrp.pizzadough.calculator.GitHubReleases
import com.rrp.pizzadough.calculator.UpdateCheck
import com.rrp.pizzadough.calculator.UpdateCheckOutcome
import java.io.FileNotFoundException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object GitHubUpdates {
    private const val LATEST =
        "https://api.github.com/repos/rocketpants8/pizzadough/releases/latest"

    fun check(currentVersion: String): UpdateCheckOutcome {
        val json = try {
            fetchLatest()
        } catch (_: FileNotFoundException) {
            return UpdateCheckOutcome.Failed(
                "There isn't a published release to compare against yet.",
            )
        } catch (_: IOException) {
            return UpdateCheckOutcome.Failed(
                "Couldn't reach GitHub. Check your connection and try again.",
            )
        }
        val release = GitHubReleases.parseLatestOrNull(json)
            ?: return UpdateCheckOutcome.Failed(
                "Couldn't read the release information from GitHub.",
            )
        return UpdateCheck.interpret(currentVersion, release)
    }

    private fun fetchLatest(): String {
        val connection = (URL(LATEST).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "PizzaDough")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            connectTimeout = 10_000
            readTimeout = 10_000
        }
        try {
            when (val code = connection.responseCode) {
                HttpURLConnection.HTTP_NOT_FOUND -> throw FileNotFoundException(LATEST)
                in 200..299 -> Unit
                else -> throw IOException("HTTP $code")
            }
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
