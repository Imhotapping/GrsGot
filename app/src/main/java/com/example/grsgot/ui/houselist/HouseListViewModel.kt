package com.example.grsgot.ui.houselist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grsgot.data.repository.CharacterRepository
import com.example.grsgot.domain.model.House
import com.example.grsgot.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HouseListViewModel(
    private val repository: CharacterRepository
) : ViewModel() {

    private val _houses = MutableStateFlow<Resource<List<House>>>(Resource.Loading)
    val houses: StateFlow<Resource<List<House>>> = _houses

    init {
        loadHouses()
    }

    private fun loadHouses() {
        viewModelScope.launch {
            _houses.value = Resource.Loading
            try {
                val characters = repository.fetchCharacters()
                val grouped = characters.groupBy { it.house }
                    .map { (houseName, chars) -> House(houseName, chars) }
                    .sortedBy { it.name }
                _houses.value = Resource.Success(grouped)
            } catch (e: Exception) {
                _houses.value = Resource.Error(e.message ?: "Unknown error")
            }
        }
    }
}