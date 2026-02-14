package com.masteren.myapplication.network

import com.masteren.myapplication.model.GcliChatRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface GcliService {
    @POST("v1/chat/completions")
    suspend fun chat(@Body body: GcliChatRequest): Response<ResponseBody>
}
