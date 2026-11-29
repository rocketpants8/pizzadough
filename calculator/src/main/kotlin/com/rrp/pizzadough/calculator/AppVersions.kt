package com.rrp.pizzadough.calculator

enum class VersionRelation { OLDER, SAME, NEWER, UNCOMPARABLE }

object AppVersions {
    fun compare(current: String, other: String): VersionRelation {
        val left = parts(current) ?: return VersionRelation.UNCOMPARABLE
        val right = parts(other) ?: return VersionRelation.UNCOMPARABLE
        val width = maxOf(left.size, right.size)
        for (index in 0 until width) {
            val difference = left.getOrElse(index) { 0 } - right.getOrElse(index) { 0 }
            if (difference != 0) {
                return if (difference < 0) VersionRelation.OLDER else VersionRelation.NEWER
            }
        }
        return VersionRelation.SAME
    }

    fun display(version: String): String {
        val trimmed = version.trim()
        val hasLeadingV = trimmed.length >= 2 &&
            (trimmed[0] == 'v' || trimmed[0] == 'V') &&
            trimmed[1].isDigit()
        return if (hasLeadingV) trimmed.substring(1) else trimmed
    }

    private fun parts(version: String): List<Int>? {
        val trimmed = version.trim()
        if (trimmed.isEmpty()) return null
        val numeric = if (trimmed[0] == 'v' || trimmed[0] == 'V') trimmed.drop(1) else trimmed
        if (numeric.isEmpty()) return null
        return numeric.split('.').map { piece ->
            if (piece.isEmpty() || piece.any { !it.isDigit() }) return null
            piece.toInt()
        }
    }
}
