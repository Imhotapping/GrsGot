package com.example.grsgot.ui.detail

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
        loadDetail()
    }

    private fun loadDetail() {
        viewModelScope.launch {
            _detail.value = try {
                Resource.Success(resolveDetail())
            } catch (e: Exception) {
                Resource.Error(e.message ?: "")
            }
        }
    }

    private suspend fun resolveDetail(): DetailData {
        characterId?.let { return loadCharacter(it) }
        houseName?.let { return loadHouse(it) }
        error("")
    }

    private suspend fun loadCharacter(id: Int): DetailData {
        val character = repository.fetchCharacters().find { it.id == id }
            ?: error("")
        return DetailData.CharacterDetail(character)
    }

    private suspend fun loadHouse(house: String): DetailData {
        val members = repository.fetchCharacters().filter { it.house == house }
        return DetailData.HouseDetail(house, members)
    }

    sealed class DetailData {
        data class CharacterDetail(val character: Character) : DetailData()
        data class HouseDetail(val houseName: String, val members: List<Character>) : DetailData()
    }
}