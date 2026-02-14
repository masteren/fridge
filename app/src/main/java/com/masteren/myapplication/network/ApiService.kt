package com.masteren.myapplication.network

import com.masteren.myapplication.model.BaseResponse
import com.masteren.myapplication.model.LoginRequest
import com.masteren.myapplication.model.LoginResponse
import com.masteren.myapplication.model.PantryResponse
import com.masteren.myapplication.model.RecognizeResponse
import com.masteren.myapplication.model.SavePantryRequest
import com.masteren.myapplication.model.SavePantryResponse
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Url

interface ApiService {
    @POST("api/mobile/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("api/mobile/logout")
    suspend fun logout(): Response<BaseResponse>

    @GET("api/mobile/pantry")
    suspend fun pantry(): Response<PantryResponse>

    @Multipart
    @POST("api/recognize")
    suspend fun recognize(@Part image: MultipartBody.Part): Response<RecognizeResponse>

    @GET("m/scan")
    suspend fun scanPage(): Response<ResponseBody>

    @GET
    suspend fun downloadFile(@Url url: String): Response<ResponseBody>

    @POST("api/mobile/pantry/save")
    suspend fun savePantry(@Body body: SavePantryRequest): Response<SavePantryResponse>
}
