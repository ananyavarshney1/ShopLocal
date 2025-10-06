package com.example.shoplocaladmin.network

import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://agraiquaohwfeypxrnvn.supabase.co"

    val instance: SupabaseStorageService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(ScalarsConverterFactory.create())
            .build()

        retrofit.create(SupabaseStorageService::class.java)
    }
}