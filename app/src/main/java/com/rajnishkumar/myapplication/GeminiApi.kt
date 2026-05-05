package com.rajnishkumar.myapplication

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface GeminiApi {

    @POST("v1beta/models/gemini-2.5-flash-lite:generateContent")
    fun generateContent(
        @Query("key") key: String,
        @Body request: GeminiRequest
    ): Call<GeminiResponse>
}