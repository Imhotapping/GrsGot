package com.example.grsgot.data.repository

import com.example.grsgot.data.api.ThronesApiService
import com.example.grsgot.data.mapper.toDomain
import com.example.grsgot.domain.model.Character
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CharacterRepository(private val api: ThronesApiService) {

    suspend fun fetchCharacters(): List<Character> = withContext(Dispatchers.IO) {
        api.getCharacters().map { it.toDomain() }
    }
}