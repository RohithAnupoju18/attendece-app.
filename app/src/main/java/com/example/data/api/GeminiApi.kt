package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun generateResponse(prompt: String, contextInfo: String = ""): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
            return@withContext "CampusAI: API Key is not configured in the Secrets panel. Here is a simulated response based on your profile:\n\nRegarding your query about '$prompt', since I'm running in offline/demo mode, I can confirm that as a 6th Semester CSE AI&ML student (GPA: 9.24), your current attendance is 84.5% and you have 2 pending assignments. Once you link a valid GEMINI_API_KEY in the AI Studio Secrets panel, I can dynamically generate personalized schedules, study notes, and predictive performance reports for you!"
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val systemInstruction = """
            You are 'CampusAI', the elite personal AI Academic Advisor and ERP Assistant for the student Rohit Anupoju (Roll Number: 22CSE108, Branch: CSE AI & ML, 6th Semester, CGPA: 9.24, current attendance: 84.5%, Hostel: Satpura Boys Hostel, Room B-304).
            Provide concise, highly professional, encouraging, and accurate answers regarding attendance, grades, scheduling, assignments, library books, placements, and campus life.
            If asked about dates, timetables, or specific database entities, reference the following local student data:
            $contextInfo
            Keep formatting clean with bullet points and bold headers. Encourage him to excel academically!
        """.trimIndent()

        try {
            val jsonBody = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", systemInstruction)
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                })
            }

            val requestBody = jsonBody.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "API call failed: Code ${response.code}, Body: $errBody")
                    return@withContext "Error: Failed to fetch response from CampusAI server (${response.code}). Check key limits."
                }

                val responseBodyStr = response.body?.string() ?: ""
                val responseJson = JSONObject(responseBodyStr)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val contentObj = candidate.optJSONObject("content")
                    val parts = contentObj?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text")
                    }
                }
                return@withContext "I received an empty response. Please try rephrasing your question."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini API call", e)
            return@withContext "Unable to connect to CampusAI. Error: ${e.localizedMessage ?: "Unknown error"}. Check internet connection."
        }
    }
}
