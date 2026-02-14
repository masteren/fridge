package com.masteren.myapplication.network

import android.content.Context
import android.util.Log
import com.masteren.myapplication.config.AppConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    @Volatile
    private var apiService: ApiService? = null
    @Volatile
    private var gcliService: GcliService? = null

    @Volatile
    private var cookieJar: PersistentCookieJar? = null

    fun cookieJar(context: Context): PersistentCookieJar {
        return cookieJar ?: synchronized(this) {
            cookieJar ?: PersistentCookieJar(context.applicationContext).also { cookieJar = it }
        }
    }

    fun api(context: Context): ApiService {
        return apiService ?: synchronized(this) {
            apiService ?: buildApi(context.applicationContext).also { apiService = it }
        }
    }

    fun gcli(context: Context): GcliService {
        return gcliService ?: synchronized(this) {
            gcliService ?: buildGcliApi(context.applicationContext).also { gcliService = it }
        }
    }

    private fun buildApi(context: Context): ApiService {
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val cookieTraceInterceptor = okhttp3.Interceptor { chain ->
            val request = chain.request()
            val cookieHeader = request.header("Cookie")
            Log.d("CookieTrace", "--> ${request.method} ${request.url} Cookie=${cookieHeader ?: "<none>"}")

            val response = chain.proceed(request)
            val setCookies = response.headers("Set-Cookie")
            if (setCookies.isNotEmpty()) {
                Log.d("CookieTrace", "<-- ${response.code} ${request.url} Set-Cookie=${setCookies.joinToString(" | ")}")
            } else {
                Log.d("CookieTrace", "<-- ${response.code} ${request.url} Set-Cookie=<none>")
            }
            response
        }

        val client = OkHttpClient.Builder()
            .cookieJar(cookieJar(context))
            .addInterceptor(cookieTraceInterceptor)
            .addInterceptor(logger)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(AppConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    private fun buildGcliApi(context: Context): GcliService {
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .cookieJar(cookieJar(context))
            .addInterceptor { chain ->
                val req = chain.request()
                val withAuth = req.newBuilder()
                    .header("Authorization", "Bearer ${AppConfig.GCLI_API_KEY}")
                    .build()
                chain.proceed(withAuth)
            }
            .addInterceptor(logger)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(40, TimeUnit.SECONDS)
            .writeTimeout(40, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(AppConfig.GCLI_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GcliService::class.java)
    }
}
