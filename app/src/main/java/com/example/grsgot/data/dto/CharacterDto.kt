package com.example.grsgot.data.dto

import com.google.gson.annotations.SerializedName

data class CharacterDto(
    @SerializedName("id") val id: Int,
    @SerializedName("firstName") val firstName: String?,
    @SerializedName("lastName") val lastName: String?,
    @SerializedName("fullName") val fullName: String?,
    @SerializedName("title") val title: String?,
    @SerializedName("family") val family: String?,
    @SerializedName("imageUrl") val imageUrl: String?   // в API поле называется imageUrl
)