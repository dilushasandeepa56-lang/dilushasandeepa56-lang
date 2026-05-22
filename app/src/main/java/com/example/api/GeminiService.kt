package com.example.api

import android.util.Log
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.example.BuildConfig
import com.example.data.QuizQuestion

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    @Json(name = "responseMimeType") val responseMimeType: String? = null,
    @Json(name = "temperature") val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class QuizQuestionJson(
    @Json(name = "questionText") val questionText: String,
    @Json(name = "optionA") val optionA: String,
    @Json(name = "optionB") val optionB: String,
    @Json(name = "optionC") val optionC: String,
    @Json(name = "optionD") val optionD: String,
    @Json(name = "correctOption") val correctOption: String,
    @Json(name = "explanation") val explanation: String,
    @Json(name = "category") val category: String
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }

    val questionJsonAdapter = moshi.adapter(QuizQuestionJson::class.java)
}

class GeminiService {

    private val apiKey: String = BuildConfig.GEMINI_API_KEY

    suspend fun explainQuestion(
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctOption: String
    ): String {
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "ලැබුණු පිළිතුර පහදා දීමට කෘතිම බුද්ධිය ක්‍රියාත්මක කරන්න Google AI Studio Secrets එකෙහි GEMINI_API_KEY ඇතුලත් කරන්න. (Please configure your GEMINI_API_KEY in AI Studio secrets to enable AI explanations)."
        }

        val prompt = """
            Explain this Japanese learning question:
            Question: $questionText
            Options:
            A) $optionA
            B) $optionB
            C) $optionC
            D) $optionD
            Correct Option is: $correctOption
            
            Provide a supportive, clear explanation detailing why the correct option is right, and explain alternative options if necessary.
            Explain in a friendly tone, incorporating both English and Sinhala translations so that a Sri Lankan student can understand easily. Keep it concise, around 3-4 paragraphs maximum, with nice bullet points.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            ),
            generationConfig = GeminiGenerationConfig(temperature = 0.7f),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = "You are a professional, friendly Japanese Language Sensei (Teacher) tutoring Sri Lankan students. Always offer explanations combining simple English and Sinhala characters (සිංහල)."))
            )
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "පිළිතුරක් ලබා ගැනීමට හැකි වූයේ නැත. කරුණාකර නැවත උත්සාහ කරන්න. (No response obtained from AI.)"
        } catch (e: Exception) {
            Log.e("GeminiService", "Error explaining question: ${e.message}", e)
            "AI සේවාව ඇමතීමේදී දෝෂයක් සිදු විය: ${e.localizedMessage}. කරුණාකර ඔබගේ අන්තර්ජාල සම්බන්ධතාවය පරීක්ෂා කරන්න."
        }
    }

    suspend fun generateCustomQuestion(topic: String): QuizQuestion? {
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return null
        }

        val prompt = """
            Generate one multiple-choice Japanese language learning quiz question about the topic: "$topic".
            The question should be suitable for a student studying Japanese (appropriate for JLPT N5-N3 level).
            You must output a JSON object with the following fields:
            - questionText: The test question (e.g., "What is the reading of..." or "Which particle fits in...")
            - optionA: Multiple choice option A (Include English or Sinhala translation in brackets, e.g., "කනවා (To eat)")
            - optionB: Multiple choice option B
            - optionC: Multiple choice option C
            - optionD: Multiple choice option D
            - correctOption: The exact string "A", "B", "C", or "D"
            - explanation: A clear educational explanation detailing why that option is correct, including English and Sinhala explanations if possible.
            - category: "$topic"
            
            Make sure your response matches the JSON structure perfectly. Do not include markdown code block characters around the response. Only return a single JSON object.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            ),
            generationConfig = GeminiGenerationConfig(
                responseMimeType = "application/json",
                temperature = 1.0f
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = "You are an automated API generator producing robust educational quiz questions in standard JSON. Your output must match the schema requested. Include Sinhala and English translations inside strings to support Sri Lankan students."))
            )
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                // Strip possible markdown
                val cleanJson = jsonText.trim()
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()
                val parsed = RetrofitClient.questionJsonAdapter.fromJson(cleanJson)
                if (parsed != null) {
                    return QuizQuestion(
                        questionText = parsed.questionText,
                        optionA = parsed.optionA,
                        optionB = parsed.optionB,
                        optionC = parsed.optionC,
                        optionD = parsed.optionD,
                        correctOption = parsed.correctOption,
                        explanation = parsed.explanation,
                        category = parsed.category,
                        isCustom = true
                    )
                }
            }
            null
        } catch (e: Exception) {
            Log.e("GeminiService", "Error generating question: ${e.message}", e)
            null
        }
    }
}
