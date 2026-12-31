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

enum class AiMode {
    SUMMARIZE,
    EXPLAIN,
    QUIZ
}

sealed class AiResult {
    data class Success(val text: String) : AiResult()
    data class Error(val message: String) : AiResult()
}

class AiRepository(
    private val apiService: GeminiApiService = RetrofitClient.geminiApiService
) {
    suspend fun summarizeNote(noteContent: String): AiResult =
        askGemini(noteContent, AiMode.SUMMARIZE)

    suspend fun askGemini(noteContent: String, mode: AiMode): AiResult {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            return AiResult.Error("Thiếu GEMINI_API_KEY trong local.properties.")
        }
        if (noteContent.isBlank()) {
            return AiResult.Error("Nội dung ghi chú đang trống.")
        }

        val model = BuildConfig.GEMINI_MODEL.ifBlank { "gemini-3.5-flash-lite" }
        val (systemInstruction, userPrompt) = when (mode) {
            AiMode.SUMMARIZE -> Pair(
                "Bạn là trợ lý học tập AI Smart Notes. Tóm tắt ngắn gọn ý chính bằng tiếng Việt trong tối đa 4 gạch đầu dòng, không dùng markdown phức tạp.",
                "Tóm tắt nội dung ghi chú sau:\n$noteContent"
            )
            AiMode.EXPLAIN -> Pair(
                "Bạn là giảng viên CNTT tận tâm. Giải thích dễ hiểu các khái niệm chính bằng tiếng Việt kèm 1 ví dụ ngắn gọn.",
                "Giải thích nội dung ghi chú sau cho sinh viên dễ hiểu:\n$noteContent"
            )
            AiMode.QUIZ -> Pair(
                "Bạn là trợ lý ôn thi. Tạo đúng 3 câu hỏi trắc nghiệm (A/B/C/D) kèm đáp án đúng ở cuối bằng tiếng Việt dựa trên nội dung được cung cấp.",
                "Tạo 3 câu hỏi ôn tập từ ghi chú sau:\n$noteContent"
            )
        }

        val request = GeminiRequest(
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction))),
            contents = listOf(
                Content(parts = listOf(Part(text = userPrompt)))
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
            val hint = when (e.code()) {
                400 -> "Yêu cầu không hợp lệ (HTTP 400)."
                403 -> "API Key sai hoặc bị từ chối quyền (HTTP 403)."
                429 -> "Vượt giới hạn lượt gọi API (HTTP 429). Vui lòng thử lại sau."
                else -> "Lỗi máy chủ HTTP ${e.code()}."
            }
            AiResult.Error(hint)
        } catch (e: IOException) {
            AiResult.Error("Không kết nối được tới máy chủ. Vui lòng kiểm tra Internet.")
        } catch (e: Exception) {
            AiResult.Error("Lỗi không xác định: ${e.localizedMessage ?: ""}")
        }
    }
}
