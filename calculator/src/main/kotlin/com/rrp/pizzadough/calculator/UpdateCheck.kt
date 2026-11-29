package com.rrp.pizzadough.calculator

data class PublishedRelease(val tagName: String, val pageUrl: String)

sealed class UpdateCheckOutcome {
    abstract val message: String
    open val pageUrl: String? = null

    data class UpToDate(val currentVersion: String) : UpdateCheckOutcome() {
        override val message: String = "You're running the latest version ($currentVersion)."
    }

    data class Ahead(val currentVersion: String, val latestVersion: String) : UpdateCheckOutcome() {
        override val message: String =
            "You're running $currentVersion, which is newer than the latest release ($latestVersion)."
    }

    data class UpdateAvailable(
        val currentVersion: String,
        val latestVersion: String,
        override val pageUrl: String,
    ) : UpdateCheckOutcome() {
        override val message: String = "Version $latestVersion is available. You're running $currentVersion."
    }

    data class Failed(override val message: String) : UpdateCheckOutcome()
}

object UpdateCheck {
    fun interpret(currentVersion: String, release: PublishedRelease): UpdateCheckOutcome {
        return when (AppVersions.compare(currentVersion, release.tagName)) {
            VersionRelation.SAME -> UpdateCheckOutcome.UpToDate(currentVersion)
            VersionRelation.NEWER -> UpdateCheckOutcome.Ahead(
                currentVersion = currentVersion,
                latestVersion = AppVersions.display(release.tagName),
            )
            VersionRelation.OLDER -> UpdateCheckOutcome.UpdateAvailable(
                currentVersion = currentVersion,
                latestVersion = AppVersions.display(release.tagName),
                pageUrl = release.pageUrl,
            )
            VersionRelation.UNCOMPARABLE -> UpdateCheckOutcome.Failed(
                "Couldn't compare this version ($currentVersion) with the latest release (${release.tagName}).",
            )
        }
    }
}
