package com.example.grsgot.ui.detail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grsgot.data.repository.CharacterRepository
import com.example.grsgot.domain.model.Character
import com.example.grsgot.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repository: CharacterRepository,
    private val characterId: Int?,
    private val houseName: String?
) : ViewModel() {

    private val _detail = MutableStateFlow<Resource<DetailData>>(Resource.Loading)
    val detail: StateFlow<Resource<DetailData>> = _detail

    init {
        Log.d("DetailVM", "init: characterId=$characterId, houseName=$houseName")
        loadDetail()
    }

    private fun loadDetail() {
        viewModelScope.launch {
            _detail.value = try {
                Resource.Success(resolveDetail())
            } catch (e: Exception) {
                Log.e("DetailVM", "loadDetail failed", e)
                Resource.Error(e.message ?: "")
            }
        }
    }

    private suspend fun resolveDetail(): DetailData {
        characterId?.let { return loadCharacter(it) }
        houseName?.takeIf { it.isNotBlank() }?.let { return loadHouse(it) }
        error("No arguments")
    }

    private suspend fun loadCharacter(id: Int): DetailData {
        val character = repository.fetchCharacters().find { it.id == id }
            ?: error("Character $id not found")
        return DetailData.CharacterDetail(character)
    }

    private suspend fun loadHouse(house: String): DetailData {
        val all = repository.fetchCharacters()
        val query = house.trim()

        val members = all.filter {
            it.house.trim().equals(query, ignoreCase = true)
        }

        Log.d("DetailVM", "loadHouse('$query') found ${members.size} of ${all.size}")

        if (members.isEmpty()) {
            val distinctHouses = all.map { it.house }.distinct().sorted()
            Log.w("DetailVM", "house '$query' NOT FOUND. Available houses: $distinctHouses")
        }

        return DetailData.HouseDetail(house, members)
    }

    sealed class DetailData {
        data class CharacterDetail(val character: Character) : DetailData()
        data class HouseDetail(val houseName: String, val members: List<Character>) : DetailData()
    }
}