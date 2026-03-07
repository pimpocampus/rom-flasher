package com.romflasher.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romflasher.app.data.models.*
import com.romflasher.app.data.repository.RomRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RomUiState(
    val roms: List<Rom> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedType: RomType? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class RomViewModel @Inject constructor(
    private val romRepository: RomRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedType = MutableStateFlow<RomType?>(null)
    private val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)

    private val deviceCodename = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val roms: StateFlow<List<Rom>> = deviceCodename
        .flatMapLatest { codename -> romRepository.getRoms(codename) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val uiState: StateFlow<RomUiState> = combine(
        roms,
        _isLoading,
        _searchQuery,
        _selectedType,
        _errorMessage
    ) { roms, loading, query, type, error ->
        val filtered = roms
            .filter { rom ->
                query.isBlank() ||
                        rom.name.contains(query, ignoreCase = true) ||
                        rom.description.contains(query, ignoreCase = true) ||
                        rom.maintainer.contains(query, ignoreCase = true)
            }
            .filter { rom -> type == null || rom.type == type }
        RomUiState(
            roms = filtered,
            isLoading = loading,
            searchQuery = query,
            selectedType = type,
            errorMessage = error
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RomUiState())

    fun setDeviceCodename(codename: String?) {
        deviceCodename.value = codename
        refreshRoms()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTypeFilter(type: RomType?) {
        _selectedType.value = type
    }

    fun refreshRoms() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            romRepository.refreshRoms(deviceCodename.value).onFailure {
                _errorMessage.value = it.message
            }
            _isLoading.value = false
        }
    }
}
