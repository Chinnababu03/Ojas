package app.ojas.planner

import app.ojas.planner.data.remote.AuthOutcome
import app.ojas.planner.data.remote.CloudBillDto
import app.ojas.planner.data.remote.CloudCheckInDto
import app.ojas.planner.data.remote.CloudFinanceDto
import app.ojas.planner.data.remote.CloudLetterDto
import app.ojas.planner.data.remote.CloudMomentDto
import app.ojas.planner.data.remote.OjasAuthSession
import app.ojas.planner.data.remote.OjasCloudClient
import app.ojas.planner.data.remote.OjasCloudSnapshot
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CloudAuthAndSyncTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun cloudSnapshot_roundTripsAllCollectionsCleanly() {
        val original = OjasCloudSnapshot(
            displayName = "Aarav",
            dailyIntention = "Move steadily today.",
            theme = "TWILIGHT",
            surfaceStyle = "FROST",
            hydrationTarget = 10,
            monthlyIncomeInr = 150000.0,
            savingsTargetInr = 250000.0,
            noSpendStreak = 4,
            finance = listOf(CloudFinanceDto("f1", "2026-12-26", "Groceries", 1850.0, false, "GROCERIES")),
            bills = listOf(CloudBillDto("b1", "House Rent", "BILLS", 22000.0, 1, "2026-12")),
            letters = listOf(CloudLetterDto("l1", "End of 2027", "Keep breathing", "2026-12-26", "2027-12-31", true, null)),
            moments = listOf(CloudMomentDto("m1", "2026-12-26", "Morning coffee", "moment_abc123.jpg", "GOOD")),
            checkIns = listOf(CloudCheckInDto("2026-12-26", 6, "GREAT", "Calm", 4, 7.5f, 50, "Tea", "Walk", "Call", false)),
        )

        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<OjasCloudSnapshot>(encoded)

        assertEquals(OjasCloudSnapshot.CURRENT_SCHEMA_VERSION, decoded.schemaVersion)
        assertEquals(original, decoded)
    }

    @Test
    fun authSession_detectsNearExpiryWithin60Seconds() {
        val sess = OjasAuthSession(
            userId = "11111111-1111-4111-8111-111111111111",
            email = "user@ojas.app",
            displayName = "Ojas",
            accessToken = "tok",
            refreshToken = "ref",
            expiresAtEpochSec = 1_000L,
        )
        assertFalse(sess.isExpiredSoon(900L))
        assertTrue(sess.isExpiredSoon(940L))
        assertTrue(sess.isExpiredSoon(1_000L))
        assertTrue(sess.isExpiredSoon(1_200L))
    }

    @Test
    fun cloudClient_enforcesHttpsAndValidatesInputsBeforeNetwork() = runTest {
        val insecure = OjasCloudClient("http://example.supabase.co", "pk_test")
        assertFalse(insecure.isConfigured)

        val empty = OjasCloudClient("", "")
        assertFalse(empty.isConfigured)

        val valid = OjasCloudClient("https://example.supabase.co", "sb_publishable_demo")
        assertTrue(valid.isConfigured)

        val badEmail = valid.signUp("Aarav", "not-an-email", "StrongPass123!")
        assertTrue(badEmail is AuthOutcome.Failure)

        val shortPass = valid.signUp("Aarav", "aarav@example.com", "12345")
        assertTrue(shortPass is AuthOutcome.Failure)

        val blankLogin = valid.signIn("", "")
        assertTrue(blankLogin is AuthOutcome.Failure)

        val unconfiguredRes = insecure.signIn("aarav@example.com", "StrongPass123!")
        assertTrue(unconfiguredRes is AuthOutcome.Failure)
    }

    @Test
    fun cloudClient_rejectsTraversalInPhotoUploadAndDownload() = runTest {
        val client = OjasCloudClient("https://example.supabase.co", "sb_publishable_demo")
        val badUidSession = OjasAuthSession(
            userId = "../other-user",
            email = "a@b.com",
            displayName = "",
            accessToken = "tok",
            refreshToken = "ref",
            expiresAtEpochSec = 9_999_999_999L,
        )
        val tmp = File("nonexistent.jpg")
        assertFalse(client.uploadMomentPhoto(badUidSession, "ok.jpg", tmp))
        assertFalse(client.downloadMomentPhoto(badUidSession, "ok.jpg", tmp))

        val goodUidSession = badUidSession.copy(userId = "11111111-1111-4111-8111-111111111111")
        assertFalse(client.uploadMomentPhoto(goodUidSession, "../escape.jpg", tmp))
        assertFalse(client.downloadMomentPhoto(goodUidSession, "sub/escape.jpg", tmp))
    }
}
