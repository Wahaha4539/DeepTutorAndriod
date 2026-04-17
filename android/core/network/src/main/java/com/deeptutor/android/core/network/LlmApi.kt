package com.deeptutor.android.core.network

import com.deeptutor.android.core.model.ChatCompletionRequest
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Streaming

interface LlmApi {
    @Streaming
    @POST("chat/completions")
    suspend fun streamChat(
        @Body request: ChatCompletionRequest,
    ): ResponseBody
}
