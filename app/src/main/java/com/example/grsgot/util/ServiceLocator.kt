package com.example.grsgot.util

import com.example.grsgot.data.api.ThronesApiService
import com.example.grsgot.data.repository.CharacterRepository
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ServiceLocator {

    private val api: ThronesApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://thronesapi.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ThronesApiService::class.java)
    }

    val characterRepository: CharacterRepository by lazy {
        CharacterRepository(api)
    }
}