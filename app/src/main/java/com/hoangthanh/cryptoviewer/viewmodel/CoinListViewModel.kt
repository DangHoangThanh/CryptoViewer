package com.hoangthanh.cryptoviewer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hoangthanh.cryptoviewer.data.model.CoinListUiState
import com.hoangthanh.cryptoviewer.data.model.CoinMarket
import com.hoangthanh.cryptoviewer.data.model.SearchCoin
import com.hoangthanh.cryptoviewer.data.model.SearchUiState
import com.hoangthanh.cryptoviewer.data.network.CoinRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class CoinListViewModel : ViewModel() {

    private val repository = CoinRepository()

    // Full unfiltered coin list from API
    private var allCoins: List<CoinMarket> = emptyList()

    private val _coinsState = MutableStateFlow<CoinListUiState>(CoinListUiState.Loading)
    val coinsState: StateFlow<CoinListUiState> = _coinsState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        loadCoins()
        observeSearchQuery()
    }

    fun loadCoins(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) {
                _isRefreshing.value = true
            } else {
                _coinsState.value = CoinListUiState.Loading
            }
            try {
                allCoins = repository.getTopCoins()
                _coinsState.value = CoinListUiState.Success(allCoins)
            } catch (e: Exception) {
                _coinsState.value = CoinListUiState.Error(
                    e.message ?: "Failed to load coins"
                )
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _searchState.value = SearchUiState.Idle
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _searchState.value = SearchUiState.Idle
    }

    private fun observeSearchQuery() {
        viewModelScope.launch {
            _searchQuery
                .debounce(400)
                .distinctUntilChanged()
                .filter { it.isNotBlank() }
                .collect { query -> performSearch(query) }
        }
    }

    private suspend fun performSearch(query: String) {
        _searchState.value = SearchUiState.Loading
        try {
            val results = repository.searchCoins(query)
            _searchState.value = SearchUiState.Success(results)
        } catch (e: Exception) {
            _searchState.value = SearchUiState.Error(
                e.message ?: "Search failed"
            )
        }
    }
}
