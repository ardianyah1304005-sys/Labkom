package com.example.data.api

import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface ApiService {

    // Registration (POST /auth/register)
    @POST("auth/register")
    suspend fun register(@Body request: RequestBody): Response<ResponseBody>

    // Login (POST /auth/login)
    @POST("auth/login")
    suspend fun login(@Body request: RequestBody): Response<ResponseBody>

    // Backup Login (POST /login) if /auth/login returns 404
    @POST("login")
    suspend fun loginBackup(@Body request: RequestBody): Response<ResponseBody>

    // Private CRUD endpoints:

    // 1. Get all computers (GET /komputers)
    @GET("komputers")
    suspend fun getComputers(@Header("Authorization") token: String): Response<ResponseBody>

    // 2. Add computer (POST /komputer)
    @POST("komputer")
    suspend fun addComputer(
        @Header("Authorization") token: String,
        @Body request: RequestBody
    ): Response<ResponseBody>

    // 3. Get computer by ID (GET /komputers/{id})
    @GET("komputers/{id}")
    suspend fun getComputerById(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<ResponseBody>

    // 4. Update computer by ID (PUT /komputers/{id})
    @PUT("komputers/{id}")
    suspend fun updateComputer(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: RequestBody
    ): Response<ResponseBody>

    // 5. Delete computer (DELETE /komputers/{id})
    @DELETE("komputers/{id}")
    suspend fun deleteComputer(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<ResponseBody>
}

object ApiClient {
    private const val BASE_URL = "https://pendataan-lab.bahri48.com/api/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val apiService: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
