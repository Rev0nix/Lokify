package com.rev0nix.civictrack

import com.rev0nix.civictrack.model.CivicUser
import com.rev0nix.civictrack.model.analyzePriority
import com.rev0nix.civictrack.model.encodeCategoryFallbackDescription
import com.rev0nix.civictrack.model.extractCategoryAndCleanDescription
import com.rev0nix.civictrack.model.formatIssueId
import com.rev0nix.civictrack.model.getCategoryName
import com.rev0nix.civictrack.model.mapToDbCategoryId
import com.rev0nix.civictrack.services.NativeUpdaterService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CivicLogicUnitTest {
    @Test
    fun formatIssueIdFormatsCorrectly() {
        assertEquals("LK-2442", formatIssueId("42"))
        assertEquals("LK-1500", formatIssueId("1500"))
        assertEquals("LK-0001", formatIssueId(""))
    }

    @Test
    fun mapToDbCategoryIdNormalizesToValidRange() {
        assertEquals(1, mapToDbCategoryId(1))
        assertEquals(1, mapToDbCategoryId(6))
        assertEquals(2, mapToDbCategoryId(2))
        assertEquals(2, mapToDbCategoryId(7))
        assertEquals(3, mapToDbCategoryId(3))
        assertEquals(3, mapToDbCategoryId(8))
        assertEquals(4, mapToDbCategoryId(4))
        assertEquals(4, mapToDbCategoryId(5))
    }

    @Test
    fun analyzePriorityDetectsUrgency() {
        assertEquals("Critical", analyzePriority("Burst main pipe", "Water flooding road"))
        assertEquals("Medium", analyzePriority("Broken streetlight", "Area is dark"))
        assertEquals("Low", analyzePriority("Minor curb chip", "Needs touch up"))
    }

    @Test
    fun isNewerVersionComparesSemverCorrectly() {
        assertTrue(NativeUpdaterService.isNewerVersion("1.5.3", "1.5.2"))
        assertTrue(NativeUpdaterService.isNewerVersion("2.0.0", "1.9.9"))
        assertFalse(NativeUpdaterService.isNewerVersion("1.5.2", "1.5.2"))
        assertFalse(NativeUpdaterService.isNewerVersion("1.4.9", "1.5.2"))
    }

    @Test
    fun civicNativeBridgeCalculatesProximityAndScore() {
        val distSame = CivicNativeBridge.calculateDistanceMeters(12.9716, 77.5946, 12.9716, 77.5946)
        assertEquals(0.0, distSame, 0.01)
        assertTrue(CivicNativeBridge.isDuplicateLocation(12.9716, 77.5946, 12.9719, 77.5948))
        assertTrue(CivicNativeBridge.calculatePriorityScore(1, 2, true) == 100)
    }

    @Test
    fun onlyOfficialOfficerEmailGetsAdminAccess() {
        val officialOfficer = CivicUser(id = "1", name = "Officer", email = "officer@lokify.in", role = "admin")
        val otherAdminEmail = CivicUser(id = "2", name = "Admin", email = "admin@lokify.in", role = "admin")
        val randomOfficerName = CivicUser(id = "3", name = "Ward Officer", email = "ward.officer@gmail.com", role = "admin")
        val govEmail = CivicUser(id = "4", name = "Gov", email = "user@city.gov.in", role = "admin")

        assertTrue(officialOfficer.isAdmin)
        assertFalse(otherAdminEmail.isAdmin)
        assertFalse(randomOfficerName.isAdmin)
        assertFalse(govEmail.isAdmin)
    }

    @Test
    fun otherCategoryIsPreservedAcrossFallbackEncoding() {
        val tagged = encodeCategoryFallbackDescription("Broken bench near park", 8)
        val (resolvedId, cleanDesc) = extractCategoryAndCleanDescription(tagged, 3)
        assertEquals(8, resolvedId)
        assertEquals("Other", getCategoryName(resolvedId))
        assertEquals("Broken bench near park", cleanDesc)
    }
}
