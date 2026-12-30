package app.ojas.planner.data.remote

import app.ojas.planner.domain.model.FinoraKpiReport
import app.ojas.planner.domain.model.MoneyRangeFilter
import app.ojas.planner.domain.util.IndianFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import java.io.File
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.Instant

/**
 * Pure native HTTPS client for Ojas's dedicated `ojas` Supabase schema & native
 * Email/Password Authentication (`/auth/v1/`). Zero Clerk or `sanctuary` coupling.
 */
class OjasCloudClient(
    private val baseUrl: String,
    private val publishableKey: String,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val isConfigured: Boolean
        get() = baseUrl.startsWith("https://") && publishableKey.isNotBlank()

    private val cleanBase: String get() = baseUrl.trim().trimEnd('/')

    private val uuidRegex = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

    private fun safeUuid(raw: String): String? = raw.trim().takeIf { uuidRegex.matches(it) }

    private fun extractError(body: String, fallback: String): String {
        return runCatching {
            val obj = json.parseToJsonElement(body).jsonObject
            obj["error_description"]?.jsonPrimitive?.contentOrNull
                ?: obj["msg"]?.jsonPrimitive?.contentOrNull
                ?: obj["message"]?.jsonPrimitive?.contentOrNull
                ?: fallback
        }.getOrDefault(fallback)
    }

    private fun parseSessionFromAuthJson(obj: JsonObject, fallbackEmail: String, fallbackName: String): OjasAuthSession? {
        val access = obj["access_token"]?.jsonPrimitive?.contentOrNull ?: return null
        val refresh = obj["refresh_token"]?.jsonPrimitive?.contentOrNull ?: return null
        val expiresIn = obj["expires_in"]?.jsonPrimitive?.longOrNull ?: 3600L
        val userObj = obj["user"]?.jsonObject
        val uid = userObj?.get("id")?.jsonPrimitive?.contentOrNull ?: return null
        val email = userObj["email"]?.jsonPrimitive?.contentOrNull ?: fallbackEmail
        val metaName = userObj["user_metadata"]?.jsonObject?.get("display_name")?.jsonPrimitive?.contentOrNull
        return OjasAuthSession(
            userId = uid,
            email = email,
            displayName = metaName?.ifBlank { fallbackName } ?: fallbackName,
            accessToken = access,
            refreshToken = refresh,
            expiresAtEpochSec = Instant.now().epochSecond + expiresIn,
        )
    }

    suspend fun signUp(displayName: String, email: String, password: String): AuthOutcome = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext AuthOutcome.Failure("Cloud server is not configured.")
        val cleanEmail = email.trim().lowercase()
        val cleanName = displayName.trim().take(40)
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return@withContext AuthOutcome.Failure("Enter a valid email address.")
        }
        if (password.length < 8) {
            return@withContext AuthOutcome.Failure("Password must be at least 8 characters.")
        }

        val payload = buildJsonObject {
            put("email", cleanEmail)
            put("password", password)
            put("data", buildJsonObject { put("display_name", cleanName) })
        }

        runCatching {
            val (code, body) = postJson("$cleanBase/auth/v1/signup", payload.toString(), bearer = null, schema = null)
            if (code !in 200..299) {
                return@withContext AuthOutcome.Failure(extractError(body, "Could not create account right now."))
            }
            val root = json.parseToJsonElement(body).jsonObject
            val session = parseSessionFromAuthJson(root, cleanEmail, cleanName)
            if (session != null) {
                AuthOutcome.Authenticated(session)
            } else {
                AuthOutcome.EmailConfirmationSent(cleanEmail)
            }
        }.getOrElse {
            AuthOutcome.Failure("Unable to reach server. Check your internet connection.")
        }
    }

    suspend fun signIn(email: String, password: String): AuthOutcome = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext AuthOutcome.Failure("Cloud server is not configured.")
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return@withContext AuthOutcome.Failure("Enter both your email and password.")
        }

        val payload = buildJsonObject {
            put("email", cleanEmail)
            put("password", password)
        }

        runCatching {
            val (code, body) = postJson(
                "$cleanBase/auth/v1/token?grant_type=password",
                payload.toString(),
                bearer = null,
                schema = null,
            )
            if (code !in 200..299) {
                return@withContext AuthOutcome.Failure(extractError(body, "Invalid email or password."))
            }
            val root = json.parseToJsonElement(body).jsonObject
            val session = parseSessionFromAuthJson(root, cleanEmail, "")
                ?: return@withContext AuthOutcome.Failure("Incomplete session returned by server.")
            AuthOutcome.Authenticated(session)
        }.getOrElse {
            AuthOutcome.Failure("Offline or unable to reach server.")
        }
    }

    suspend fun refreshSession(current: OjasAuthSession): OjasAuthSession? = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext null
        val payload = buildJsonObject { put("refresh_token", current.refreshToken) }
        runCatching {
            val (code, body) = postJson(
                "$cleanBase/auth/v1/token?grant_type=refresh_token",
                payload.toString(),
                bearer = null,
                schema = null,
            )
            if (code !in 200..299) return@withContext null
            val root = json.parseToJsonElement(body).jsonObject
            parseSessionFromAuthJson(root, current.email, current.displayName)
        }.getOrNull()
    }

    suspend fun signOut(accessToken: String) = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext
        runCatching {
            postJson("$cleanBase/auth/v1/logout", "{}", bearer = accessToken, schema = null)
        }
    }

    suspend fun pushSnapshot(
        session: OjasAuthSession,
        snapshot: OjasCloudSnapshot,
        expectedUpdatedAt: String?,
        force: Boolean = false,
    ): CloudPushOutcome = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext CloudPushOutcome.Error("Cloud sync is not configured.")
        runCatching {
            // Upsert user profile in `ojas.profiles`
            val profileBody = buildJsonObject {
                put("id", session.userId)
                put("display_name", snapshot.displayName.take(40))
                put("daily_intention", snapshot.dailyIntention.take(140))
                put("theme", snapshot.theme)
                put("surface_style", snapshot.surfaceStyle)
                put("hydration_target", snapshot.hydrationTarget)
                put("monthly_income_inr", snapshot.monthlyIncomeInr)
                put("savings_target_inr", snapshot.savingsTargetInr)
                put("no_spend_streak", snapshot.noSpendStreak)
            }
            postJson(
                "$cleanBase/rest/v1/profiles?on_conflict=id",
                profileBody.toString(),
                bearer = session.accessToken,
                schema = "ojas",
                prefer = "resolution=merge-duplicates",
            )

            // Atomic compare-and-swap snapshot RPC in `ojas` schema
            val stateEl = json.parseToJsonElement(json.encodeToString(snapshot))
            val rpcPayload = buildJsonObject {
                put("p_schema_version", snapshot.schemaVersion)
                put("p_state", stateEl)
                if (expectedUpdatedAt != null) put("p_expected_updated_at", expectedUpdatedAt)
                put("p_force", force)
            }
            val (code, body) = postJson(
                "$cleanBase/rest/v1/rpc/upsert_snapshot_if_match",
                rpcPayload.toString(),
                bearer = session.accessToken,
                schema = "ojas",
            )
            if (code !in 200..299) {
                return@withContext CloudPushOutcome.Error(
                    extractError(body, "Cloud sync failed (HTTP $code). Ensure `ojas` schema is exposed in Supabase."),
                )
            }
            val rec = json.parseToJsonElement(body).jsonObject
            when {
                rec["ok"]?.jsonPrimitive?.booleanOrNull == true -> {
                    CloudPushOutcome.Success(rec["updated_at"]?.jsonPrimitive?.contentOrNull ?: Instant.now().toString())
                }
                rec["newer_schema"]?.jsonPrimitive?.booleanOrNull == true -> CloudPushOutcome.NewerSchema
                rec["conflict"]?.jsonPrimitive?.booleanOrNull == true -> {
                    CloudPushOutcome.Conflict(rec["server_updated_at"]?.jsonPrimitive?.contentOrNull)
                }
                else -> CloudPushOutcome.Error(rec["error"]?.jsonPrimitive?.contentOrNull ?: "Sync rejected.")
            }
        }.getOrElse {
            CloudPushOutcome.Error("Offline — all changes stay saved locally on your phone.")
        }
    }

    suspend fun pullSnapshot(session: OjasAuthSession): CloudPullOutcome = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext CloudPullOutcome.Error("Cloud sync is not configured.")
        runCatching {
            val encodedUid = URLEncoder.encode(session.userId, "UTF-8")
            val url = "$cleanBase/rest/v1/user_snapshots?user_id=eq.$encodedUid&select=state,updated_at,schema_version"
            val (code, body) = getJson(url, session.accessToken, schema = "ojas")
            if (code !in 200..299) {
                return@withContext CloudPullOutcome.Error(extractError(body, "Could not fetch cloud backup (HTTP $code)."))
            }
            val arr = json.parseToJsonElement(body).jsonArray
            if (arr.isEmpty()) return@withContext CloudPullOutcome.Empty
            val row = arr[0].jsonObject
            val version = row["schema_version"]?.jsonPrimitive?.intOrNull ?: 1
            if (version > OjasCloudSnapshot.CURRENT_SCHEMA_VERSION) return@withContext CloudPullOutcome.NewerSchema
            val stateObj = row["state"] ?: return@withContext CloudPullOutcome.Empty
            val parsed = json.decodeFromString<OjasCloudSnapshot>(stateObj.toString())
            val updatedAt = row["updated_at"]?.jsonPrimitive?.contentOrNull ?: Instant.now().toString()
            CloudPullOutcome.Found(parsed, updatedAt)
        }.getOrElse {
            CloudPullOutcome.Error("Offline — unable to reach cloud backup.")
        }
    }

    suspend fun fetchFinoraKpis(
        session: OjasAuthSession,
        range: MoneyRangeFilter,
    ): Result<FinoraKpiReport> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(IllegalStateException("Cloud server is not configured."))
        runCatching {
            val rpcPayload = buildJsonObject {
                put("p_range", range.rpcKey)
            }
            val (code, body) = postJson(
                "$cleanBase/rest/v1/rpc/get_finora_kpis",
                rpcPayload.toString(),
                bearer = session.accessToken,
                schema = "ojas",
            )
            if (code !in 200..299) {
                error(extractError(body, "Finora sync failed (HTTP $code). Run the latest `ojas` SQL migration."))
            }
            val obj = json.parseToJsonElement(body).jsonObject
            FinoraKpiReport(
                linked = obj["linked"]?.jsonPrimitive?.booleanOrNull ?: false,
                range = obj["range"]?.jsonPrimitive?.contentOrNull ?: range.rpcKey,
                netWorthInr = obj["netWorth"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                assetsInr = obj["assets"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                liabilitiesInr = obj["liabilities"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                incomeInr = obj["income"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                totalExpenseInr = obj["totalExpense"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                savingsInr = obj["savings"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                savingsRatePct = obj["savingsRatePct"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                creditSpendsInr = obj["creditSpends"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                creditLimitInr = obj["creditLimit"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                creditUtilizationPct = obj["creditUtilizationPct"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                syncedAtIso = Instant.now().toString(),
            )
        }
    }

    suspend fun uploadMomentPhoto(session: OjasAuthSession, fileName: String, file: File): Boolean =
        withContext(Dispatchers.IO) {
            val safe = IndianFormat.sanitizeRelativeFileName(fileName) ?: return@withContext false
            val uid = safeUuid(session.userId) ?: return@withContext false
            if (!isConfigured || !file.exists()) return@withContext false
            runCatching {
                val url = URL("$cleanBase/storage/v1/object/ojas-moments/$uid/$safe")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15_000
                    readTimeout = 15_000
                    doOutput = true
                    setRequestProperty("apikey", publishableKey)
                    setRequestProperty("Authorization", "Bearer ${session.accessToken}")
                    setRequestProperty("Content-Type", "image/jpeg")
                    setRequestProperty("x-upsert", "true")
                }
                try {
                    conn.outputStream.use { os -> file.inputStream().use { it.copyTo(os) } }
                    conn.responseCode in 200..299
                } finally {
                    conn.disconnect()
                }
            }.getOrDefault(false)
        }

    suspend fun downloadMomentPhoto(session: OjasAuthSession, fileName: String, destFile: File): Boolean =
        withContext(Dispatchers.IO) {
            val safe = IndianFormat.sanitizeRelativeFileName(fileName) ?: return@withContext false
            val uid = safeUuid(session.userId) ?: return@withContext false
            if (!isConfigured) return@withContext false
            runCatching {
                val url = URL("$cleanBase/storage/v1/object/authenticated/ojas-moments/$uid/$safe")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 15_000
                    readTimeout = 15_000
                    setRequestProperty("apikey", publishableKey)
                    setRequestProperty("Authorization", "Bearer ${session.accessToken}")
                }
                try {
                    if (conn.responseCode !in 200..299) return@withContext false
                    destFile.parentFile?.mkdirs()
                    conn.inputStream.use { ins -> destFile.outputStream().use { ins.copyTo(it) } }
                    true
                } finally {
                    conn.disconnect()
                }
            }.getOrDefault(false)
        }

    private fun postJson(
        endpoint: String,
        body: String,
        bearer: String?,
        schema: String?,
        prefer: String? = null,
    ): Pair<Int, String> {
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 12_000
            readTimeout = 12_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("apikey", publishableKey)
            if (bearer != null) setRequestProperty("Authorization", "Bearer $bearer")
            if (schema != null) {
                setRequestProperty("Accept-Profile", schema)
                setRequestProperty("Content-Profile", schema)
            }
            if (prefer != null) setRequestProperty("Prefer", prefer)
        }
        return try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
            code to text
        } finally {
            conn.disconnect()
        }
    }

    private fun getJson(endpoint: String, bearer: String, schema: String): Pair<Int, String> {
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 12_000
            setRequestProperty("apikey", publishableKey)
            setRequestProperty("Authorization", "Bearer $bearer")
            setRequestProperty("Accept-Profile", schema)
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
            code to text
        } finally {
            conn.disconnect()
        }
    }
}
