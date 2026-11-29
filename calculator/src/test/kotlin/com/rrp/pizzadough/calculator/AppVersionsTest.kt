package com.rrp.pizzadough.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

class AppVersionsTest {
    @Test
    fun leadingVIsTheSameVersion() {
        assertEquals(VersionRelation.SAME, AppVersions.compare("1.0", "v1.0"))
        assertEquals(VersionRelation.SAME, AppVersions.compare("1.0", "V1.0"))
    }

    @Test
    fun trailingZerosDoNotChangeTheVersion() {
        assertEquals(VersionRelation.SAME, AppVersions.compare("1.0", "1.0.0"))
    }

    @Test
    fun numericPartsAreNotComparedAsText() {
        assertEquals(VersionRelation.OLDER, AppVersions.compare("1.2", "1.10"))
        assertEquals(VersionRelation.NEWER, AppVersions.compare("1.10", "1.2"))
    }

    @Test
    fun patchReleaseIsNewerThanTheCurrentVersion() {
        assertEquals(VersionRelation.OLDER, AppVersions.compare("1.0", "v1.0.1"))
        assertEquals(VersionRelation.NEWER, AppVersions.compare("1.0.1", "v1.0"))
    }

    @Test
    fun nonNumericTagsCannotBeCompared() {
        assertEquals(VersionRelation.UNCOMPARABLE, AppVersions.compare("1.0", "nightly"))
        assertEquals(VersionRelation.UNCOMPARABLE, AppVersions.compare("", "1.0"))
        assertEquals(VersionRelation.UNCOMPARABLE, AppVersions.compare("1.0-beta", "1.0"))
    }

    @Test
    fun displayStripsASingleLeadingV() {
        assertEquals("1.2.0", AppVersions.display("v1.2.0"))
        assertEquals("1.2.0", AppVersions.display("V1.2.0"))
        assertEquals("1.2.0", AppVersions.display("1.2.0"))
    }
}
