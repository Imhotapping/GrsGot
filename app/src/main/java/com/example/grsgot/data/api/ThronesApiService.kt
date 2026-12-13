package com.example.grsgot.data.api

import com.example.grsgot.data.dto.CharacterDto
import retrofit2.http.GET

interface ThronesApiService {
    @GET("api/v2/Characters")
    suspend fun getCharacters(): List<CharacterDto>
}