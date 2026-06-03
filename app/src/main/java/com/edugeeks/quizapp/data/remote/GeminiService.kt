package com.edugeeks.quizapp.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiService @Inject constructor() {

    companion object {
        // Paste your Gemini API key here
        private const val API_KEY = "your_api_key_here"
        private const val BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$API_KEY"
    }

    suspend fun getStudyTips(score: Int, total: Int, percentage: Int): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val prompt = """
                    A student just completed an Android development quiz.
                    Score: $score out of $total ($percentage%)
                    
                    Based on this score, give 3 short, specific, encouraging study tips 
                    to help them improve their Android development knowledge.
                    Keep each tip under 2 sentences. Use emojis. Be motivating.
                """.trimIndent()

                val response = callGeminiApi(prompt)
                Result.success(response)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getHint(questionText: String, options: List<String>): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val prompt = """
                    Give a helpful hint for this Android development quiz question 
                    WITHOUT revealing the answer directly.
                    
                    Question: $questionText
                    Options: ${options.joinToString(", ")}
                    
                    Give ONE short hint (max 2 sentences) that helps the student 
                    think in the right direction. Do not say which option is correct.
                """.trimIndent()

                val response = callGeminiApi(prompt)
                Result.success(response)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    private fun callGeminiApi(prompt: String): String {
        val url = URL(BASE_URL)
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.setRequestProperty("Content-Type", "application/json")
        connection.doOutput = true
        connection.connectTimeout = 15000
        connection.readTimeout = 15000

        val requestBody = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            })
        }.toString()

        connection.outputStream.use { it.write(requestBody.toByteArray()) }

        val responseCode = connection.responseCode
        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw Exception("API Error: $responseCode")
        }

        val response = BufferedReader(InputStreamReader(connection.inputStream))
            .use { it.readText() }

        val jsonResponse = JSONObject(response)
        return jsonResponse
            .getJSONArray("candidates")
            .getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
    }
}