package com.example.shoplocaladmin.network

import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.PUT
import retrofit2.http.Path

interface SupabaseStorageService {
    @PUT("storage/v1/object/{bucket}/{filename}")
    fun uploadImage(
        @Header("Authorization") authHeader: String,
        @Path("bucket") bucket: String,
        @Path("filename") filename: String,
        @Body image: RequestBody
    ): Call<ResponseBody>
}