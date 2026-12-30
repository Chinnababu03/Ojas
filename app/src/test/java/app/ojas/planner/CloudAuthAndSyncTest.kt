package app.ojas.planner

import app.ojas.planner.data.remote.AuthOutcome
import app.ojas.planner.data.remote.CloudBillDto
import app.ojas.planner.data.remote.CloudCareProductDto
import app.ojas.planner.data.remote.CloudCheckInDto
import app.ojas.planner.data.remote.CloudEventDto
import app.ojas.planner.data.remote.CloudFinanceDto
import app.ojas.planner.data.remote.CloudFoodLogDto
import app.ojas.planner.data.remote.CloudGoalDto
import app.ojas.planner.data.remote.CloudLetterDto
import app.ojas.planner.data.remote.CloudMomentDto
import app.ojas.planner.data.remote.CloudWorkoutDto
import app.ojas.planner.data.remote.OjasAuthSession
import app.ojas.planner.data.remote.OjasCloudClient
import app.ojas.planner.data.remote.OjasCloudSnapshot
import app.ojas.planner.domain.model.BackdropMode
import app.ojas.planner.domain.model.CareProduct
import app.ojas.planner.domain.model.FinoraKpiReport
import app.ojas.planner.domain.model.OjasThemeId
import app.ojas.planner.ui.components.resolveEffectiveBackdrop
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
    fun cloudSnapshot_v2RoundTripsAllCollectionsCleanly() {
        val original = OjasCloudSnapshot(
            displayName = "Charan",
            dailyIntention = "Move steadily today.",
            theme = "TWILIGHT",
            surfaceStyle = "FROST",
            backdropMode = "AURORA",
            hydrationTarget = 10,
            dailyStepGoal = 10000,
            dailyCalorieGoal = 2200,
            dailyProteinGoalG = 130,
            monthlyIncomeInr = 150000.0,
            savingsTargetInr = 250000.0,
            noSpendStreak = 4,
            events = listOf(CloudEventDto("e1", "2026-12-30", "10:00", "Sprint Review", "weekly", "11:00", false, "Google Meet", "Demo v2", "Meeting", 10)),
            careProducts = listOf(CloudCareProductDto("cp1", "Sunscreen SPF 50", "Skincare", "2027-08-01", 1, 1, "2026-12-30", 48, 5, "Minimalist", "ml", 50.0, 48.5, 1.5, "AM", 12)),
            finance = listOf(CloudFinanceDto("f1", "2026-12-26", "Groceries", 1850.0, false, "GROCERIES")),
            bills = listOf(CloudBillDto("b1", "House Rent", "BILLS", 22000.0, 1, "2026-12")),
            letters = listOf(CloudLetterDto("l1", "End of 2027", "Keep breathing", "2026-12-26", "2027-12-31", true, null)),
            moments = listOf(CloudMomentDto("m1", "2026-12-26", "Morning coffee", "moment_abc123.jpg", "GOOD", true)),
            workouts = listOf(CloudWorkoutDto("w1", "2026-12-30", "Push", "Bench Press", 4, 10, 60.0, 25, 180, "")),
            foodLogs = listOf(CloudFoodLogDto("fd1", "2026-12-30", "Lunch", "Paneer Bhurji", 320, 22, 10, 20, "150g")),
            personalGoals = listOf(CloudGoalDto("g1", "Read 12 Books", "Learning", 4.0, 12.0, "books", "2027-12-31", false)),
            checkIns = listOf(CloudCheckInDto("2026-12-26", 6, "GREAT", "Calm", 4, 7.5f, 50, "Tea", "Walk", "Call", false, 8400, "Restful", 10)),
        )

        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<OjasCloudSnapshot>(encoded)

        assertEquals(OjasCloudSnapshot.CURRENT_SCHEMA_VERSION, decoded.schemaVersion)
        assertEquals(original, decoded)
    }

    @Test
    fun careProductVolumeAndThemeAndIstBackdrop_behaveCorrectly() {
        val sunscreen = CareProduct(
            id = "s1",
            name = "Sunscreen SPF 50",
            category = "Skincare",
            unit = "ml",
            totalAmount = 50.0,
            remainingAmount = 48.5,
            usagePerLog = 1.5,
        )
        assertFalse(sunscreen.isLowStock)
        assertEquals("48.5 ml", CareProduct.formatAmount(sunscreen.remainingAmount, sunscreen.unit))
        assertEquals("50 ml", CareProduct.formatAmount(sunscreen.totalAmount, sunscreen.unit))
        assertTrue(sunscreen.copy(remainingAmount = 5.0).isLowStock)

        assertEquals(OjasThemeId.PEARL, OjasThemeId.fromStored("MEADOW"))
        assertEquals(OjasThemeId.TWILIGHT, OjasThemeId.fromStored("MATCHA_NIGHT"))

        assertEquals(BackdropMode.SUNRISE, resolveEffectiveBackdrop(BackdropMode.AUTO_IST, 6))
        assertEquals(BackdropMode.CLEAR_SKY, resolveEffectiveBackdrop(BackdropMode.AUTO_IST, 12))
        assertEquals(BackdropMode.GOLDEN_DUSK, resolveEffectiveBackdrop(BackdropMode.AUTO_IST, 18))
        assertEquals(BackdropMode.STARLIGHT, resolveEffectiveBackdrop(BackdropMode.AUTO_IST, 22))
        assertEquals(BackdropMode.AURORA, resolveEffectiveBackdrop(BackdropMode.AURORA, 12))

        val kpi = FinoraKpiReport(linked = true, range = "6m", netWorthInr = 1250000.0, assetsInr = 1500000.0, liabilitiesInr = 250000.0)
        assertEquals(kpi, json.decodeFromString<FinoraKpiReport>(json.encodeToString(kpi)))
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
