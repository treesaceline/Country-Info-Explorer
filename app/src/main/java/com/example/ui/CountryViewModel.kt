package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Country
import com.example.data.CountryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CountryUiState {
    object Loading : CountryUiState
    data class Success(val countries: List<Country>) : CountryUiState
    data class Error(val message: String, val isNotFound: Boolean = false) : CountryUiState
}

class CountryViewModel(
    private val repository: CountryRepository = CountryRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<CountryUiState>(CountryUiState.Loading)
    val uiState: StateFlow<CountryUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCountry = MutableStateFlow<Country?>(null)
    val selectedCountry: StateFlow<Country?> = _selectedCountry.asStateFlow()

    private var allCountries = listOf<Country>()

    init {
        fetchCountries()
    }

    fun fetchCountries() {
        viewModelScope.launch {
            _uiState.value = CountryUiState.Loading
            try {
                val list = repository.getAllCountries().sortedBy { it.name.common }
                allCountries = list
                _uiState.value = CountryUiState.Success(list)
            } catch (e: Exception) {
                _uiState.value = CountryUiState.Error(
                    message = "Could not fetch world countries. Please check your internet connection.",
                    isNotFound = false
                )
            }
        }
    }

    fun selectCountry(country: Country?) {
        _selectedCountry.value = country
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        filterCountries(query)
    }

    private fun filterCountries(query: String) {
        if (allCountries.isEmpty()) {
            // If the initial big pull is still loading or failed, do direct network check if they press enter
            return
        }

        if (query.isBlank()) {
            _uiState.value = CountryUiState.Success(allCountries)
            return
        }

        val filtered = allCountries.filter { country ->
            country.name.common.contains(query, ignoreCase = true) ||
                    (country.capital?.any { it.contains(query, ignoreCase = true) } == true) ||
                    (country.region?.contains(query, ignoreCase = true) == true) ||
                    (country.cca3?.contains(query, ignoreCase = true) == true)
        }

        if (filtered.isEmpty()) {
            _uiState.value = CountryUiState.Error(
                message = "No countries matched \"$query\". Check your spelling!",
                isNotFound = true
            )
        } else {
            _uiState.value = CountryUiState.Success(filtered)
        }
    }

    fun performNetworkSearch() {
        val query = _searchQuery.value.trim()
        if (query.isEmpty()) {
            _uiState.value = CountryUiState.Success(allCountries)
            return
        }

        viewModelScope.launch {
            _uiState.value = CountryUiState.Loading
            try {
                val results = repository.getCountriesByName(query)
                _uiState.value = CountryUiState.Success(results)
            } catch (e: retrofit2.HttpException) {
                if (e.code() == 404) {
                    _uiState.value = CountryUiState.Error(
                        message = "REST API: No countries found for \"$query\". Check your spelling!",
                        isNotFound = true
                    )
                } else {
                    _uiState.value = CountryUiState.Error("Server error occurred. Status: ${e.code()}", isNotFound = false)
                }
            } catch (e: Exception) {
                _uiState.value = CountryUiState.Error("Failed to connect to Rest Countries server.", isNotFound = false)
            }
        }
    }
}
