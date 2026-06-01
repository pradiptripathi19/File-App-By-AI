package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit
import java.util.Locale

// --- Moshi Classes for Retrofit/Gemini API ---

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent?
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>?
)

class GeminiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val requestAdapter = moshi.adapter(GeminiRequest::class.java)
    private val responseAdapter = moshi.adapter(GeminiResponse::class.java)

    suspend fun getStorageSuggestions(stats: StorageStats, query: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("placeholder", ignoreCase = true)) {
            return@withContext getOfflineSuggestions(stats, query)
        }

        val prompt = """
            User Query: "$query"
            
            Current Storage Status:
            - Used space: ${(stats.usedSpace / 1_000_000_000.0).format(2)} GB
            - Free space: ${(stats.freeSpace / 1_000_000_000.0).format(2)} GB
            - Total space: ${(stats.totalSpace / 1_000_000_000.0).format(2)} GB
            
            Categorized Files size:
            - Images: ${(stats.imagesSize / 1_000_000.0).format(2)} MB
            - Videos: ${(stats.videosSize / 1_000_000.0).format(2)} MB
            - Audio: ${(stats.audioSize / 1_000_000.0).format(2)} MB
            - Documents: ${(stats.documentsSize / 1_000_000.0).format(2)} MB
            - APK installers: ${(stats.apksSize / 1_000_000.0).format(2)} MB
            - Compressed Archives: ${(stats.archivesSize / 1_000_000.0).format(2)} MB
            
            Optimization details:
            - Duplicates count: ${stats.duplicatesCount} items (${(stats.duplicatesSize / 1_000_000.0).format(2)} MB)
            - Safe cleanable Junk (Temp/Cache): ${(stats.junkSize / 1_000_000.0).format(2)} MB
            - Files larger than 100MB count: ${stats.largeFilesCount} items
            
            Suggest how the user can organize their files, clean junk, secure vault items, or manage large archives. Let's make it highly personal, engaging, with short bullet points, and directly answer the query.
        """.trimIndent()

        val requestBodyObject = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(prompt)))),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(
                "You are FileAI, the embedded expert storage intelligence inside the 'File' manager. Provide smart, actionable, concise, design-focused suggestions on storage cleaning, duplicate organization, security vault tips, and directory layout. Keep it friendly, brief (under 120 words), and structured in clean markdown bullet list format. Do not use generic answers."
            )))
        )

        val jsonRequest = requestAdapter.toJson(requestBodyObject)
        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = jsonRequest.toRequestBody(mediaType)

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .header("Content-Type", "application/json")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string() ?: ""
                if (response.isSuccessful && responseBody.isNotEmpty()) {
                    val apiRes = responseAdapter.fromJson(responseBody)
                    apiRes?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                        ?: "Sorry, FileAI was unable to compute suggestions. Please verify your connection."
                } else {
                    getOfflineSuggestions(stats, query)
                }
            }
        } catch (e: Exception) {
            getOfflineSuggestions(stats, query)
        }
    }

    private fun getOfflineSuggestions(stats: StorageStats, query: String): String {
        val q = query.lowercase()
        return when {
            q.contains("clean") || q.contains("junk") || q.contains("optimize") -> {
                """
                **FileAI Space Clean Suggestions:**
                *   🧹 **Clear Cache files:** You have **${(stats.junkSize / 1_000_000.0).format(1)} MB** of safe-to-clean junk files. Singlet-tap "Run Junk Cleaner" on the dashboard to free up space.
                *   📦 **Uninstall redundant APKs:** You have **${(stats.apksSize / 1_000_000.0).format(1)} MB** of raw app installers in your `/APKs` folder. Extract and back up active items, then sweep old versions.
                *   📂 **Purge Empty Folders:** Remove orphaned empty directories under Documents.
                """.trimIndent()
            }
            q.contains("duplicate") || q.contains("double") -> {
                """
                **FileAI Duplicate Finder Tips:**
                *   👯 **Double trouble:** We found **${stats.duplicatesCount} duplicate files** wasting **${(stats.duplicatesSize / 1_000_000.0).format(1)} MB**.
                *   ⚖️ **Smart Scan:** Leverage our hash analyzer to sweep exact matches (e.g. `Backup_Selfie_Sunset.jpg` vs `Selfie_Sunset.jpg`) while keeping your original copies completely safe!
                """.trimIndent()
            }
            q.contains("vault") || q.contains("secure") || q.contains("privacy") || q.contains("encrypt") -> {
                """
                **FileAI Privacy & Vault Tips:**
                *   🛡️ **Double-layer Encryption:** Store bank stubs, contract copies, and private videos directly inside your Secure Vault.
                *   🔐 **Biometric Integration:** Pair PIN locks with Fingerprint lock for split-second local access.
                *   🥷 **Secure Shred:** Do not just "delete" private items—use the **File Shredder** option to securely overwrite sectors 3 times, making data extraction impossible!
                """.trimIndent()
            }
            else -> {
                """
                **FileAI Storage Insights:**
                *   📊 **Capacity Check:** Your storage is ${(stats.usedSpace * 100 / stats.totalSpace)}% full. You have **${(stats.freeSpace / 1_000_000_000.0).format(1)} GB** free space remaining.
                *   📈 **Heavy Files:** Find **${stats.largeFilesCount} large files** in `/Movies` averaging >100MB each. Compression inside archives can reduce movie file size by up to 35%!
                *   🏷️ **Color tagging:** Smart-tag your active sheets with a red color tag to bypass directory surfing.
                """.trimIndent()
            }
        }
    }

    private fun Double.format(digits: Int) = String.format(Locale.US, "%.${digits}f", this)
}
