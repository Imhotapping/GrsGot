package com.example.grsgot.ui.characterlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grsgot.data.repository.CharacterRepository
import com.example.grsgot.domain.model.Character
import com.example.grsgot.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CharacterListViewModel(
    private val repository: CharacterRepository
) : ViewModel() {

    private val _characters = MutableStateFlow<Resource<List<Character>>>(Resource.Loading)
    val characters: StateFlow<Resource<List<Character>>> = _characters

    private var allCharacters: List<Character> = emptyList()

    init {
        loadCharacters()
    }

    fun loadCharacters() {
        viewModelScope.launch {
            _characters.value = Resource.Loading
            try {
                allCharacters = repository.fetchCharacters()
                _characters.value = Resource.Success(allCharacters)
            } catch (e: Exception) {
                _characters.value = Resource.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun filter(query: String) {
        val filtered = if (query.isBlank()) allCharacters
        else allCharacters.filter {
            it.fullName.contains(query, ignoreCase = true) ||
                    it.house.contains(query, ignoreCase = true)
        }
        _characters.value = Resource.Success(filtered)
    }
}