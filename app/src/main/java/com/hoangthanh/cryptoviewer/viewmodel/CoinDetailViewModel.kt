package com.hoangthanh.cryptoviewer.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hoangthanh.cryptoviewer.data.model.ChartRange
import com.hoangthanh.cryptoviewer.data.model.ChartUiState
import com.hoangthanh.cryptoviewer.data.model.CoinDetailUiState
import com.hoangthanh.cryptoviewer.data.network.CoinRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CoinDetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val repository = CoinRepository()
    private val coinId: String = checkNotNull(savedStateHandle["coinId"])

    private val _detailState = MutableStateFlow<CoinDetailUiState>(CoinDetailUiState.Loading)
    val detailState: StateFlow<CoinDetailUiState> = _detailState.asStateFlow()

    private val _chartState = MutableStateFlow<ChartUiState>(ChartUiState.Loading)
    val chartState: StateFlow<ChartUiState> = _chartState.asStateFlow()

    private val _selectedRange = MutableStateFlow(ChartRange.WEEK_1)
    val selectedRange: StateFlow<ChartRange> = _selectedRange.asStateFlow()

    private var chartJob: Job? = null

    init {
        loadDetail()
        loadChart(ChartRange.WEEK_1)
    }

    fun loadDetail() {
        viewModelScope.launch {
            _detailState.value = CoinDetailUiState.Loading
            try {
                val detail = repository.getCoinDetail(coinId)
                _detailState.value = CoinDetailUiState.Success(detail)
            } catch (e: Exception) {
                _detailState.value = CoinDetailUiState.Error(
                    e.message ?: "Failed to load coin details"
                )
            }
        }
    }

    fun onRangeSelected(range: ChartRange) {
        _selectedRange.value = range
        loadChart(range)
    }

    private fun loadChart(range: ChartRange) {
        chartJob?.cancel()
        chartJob = viewModelScope.launch {
            _chartState.value = ChartUiState.Loading
            try {
                val points = repository.getCoinChart(coinId, range.days)
                _chartState.value = ChartUiState.Success(points)
            } catch (e: Exception) {
                _chartState.value = ChartUiState.Error(
                    e.message ?: "Failed to load chart"
                )
            }
        }
    }
}
