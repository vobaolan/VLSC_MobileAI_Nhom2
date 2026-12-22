package vn.edu.vlsc.mobileainhom2.repository

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import vn.edu.vlsc.mobileainhom2.BuildConfig
import vn.edu.vlsc.mobileainhom2.data.remote.Content
import vn.edu.vlsc.mobileainhom2.data.remote.GeminiApiService
import vn.edu.vlsc.mobileainhom2.data.remote.GeminiRequest
import vn.edu.vlsc.mobileainhom2.data.remote.Part
import vn.edu.vlsc.mobileainhom2.data.remote.RetrofitClient
import java.io.IOException

sealed class AiResult {
    data class Success(val text: String) : AiResult()
    data class Error(val message: String) : AiResult()
}

class AiRepository(
    private val apiService: GeminiApiService = RetrofitClient.geminiApiService
) {
    suspend fun summarizeNote(noteContent: String): AiResult {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            return AiResult.Error("Thiếu GEMINI_API_KEY trong local.properties.")
        }

        val model = BuildConfig.GEMINI_MODEL.ifBlank { "gemini-3.5-flash-lite" }
        val systemInstruction = "Bạn là trợ lý học tập AI Smart Notes. Tóm tắt ngắn gọn ý chính bằng tiếng Việt trong tối đa 3 gạch đầu dòng."
        val request = GeminiRequest(
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction))),
            contents = listOf(
                Content(parts = listOf(Part(text = "Tóm tắt nội dung ghi chú sau:\n$noteContent")))
            )
        )

        return try {
            val response = apiService.generateContent(
                model = model,
                apiKey = apiKey,
                request = request
            )
            val text = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull { !it.text.isNullOrBlank() }
                ?.text
                ?.trim()

            if (text.isNullOrBlank()) {
                AiResult.Error("Gemini không trả về nội dung.")
            } else {
                AiResult.Success(text)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            AiResult.Error("Lỗi HTTP ${e.code()}: Kiểm tra khóa API hoặc hạn mức.")
        } catch (e: IOException) {
            AiResult.Error("Không kết nối được tới máy chủ. Kiểm tra mạng.")
        } catch (e: Exception) {
            AiResult.Error("Lỗi: ${e.localizedMessage ?: "Không xác định"}")
        }
    }
}
