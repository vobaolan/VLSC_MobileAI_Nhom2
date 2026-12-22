package vn.edu.vlsc.mobileainhom2.data.remote

import com.google.gson.annotations.SerializedName

data class GeminiRequest(
    @SerializedName("system_instruction")
    val systemInstruction: Content? = null,
    val contents: List<Content>
)

data class Content(
    val parts: List<Part>
)

data class Part(
    val text: String? = null
)

data class GeminiResponse(
    val candidates: List<Candidate>? = null
)

data class Candidate(
    val content: Content? = null
)
