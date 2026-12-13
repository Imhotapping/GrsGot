package com.example.grsgot.data.mapper

import com.example.grsgot.domain.model.Character
import com.example.grsgot.data.dto.CharacterDto

fun CharacterDto.toDomain(): Character = Character(
    id = id,
    fullName = fullName ?: "$firstName $lastName".trim(),
    title = title ?: "Unknown",
    house = family ?: "No house",
    imageUrl = imageUrl ?: ""
)