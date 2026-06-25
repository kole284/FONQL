package com.kole.fonql.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kole.fonql.api.ApiClient
import com.kole.fonql.data.QueryRepository
import com.kole.fonql.model.QueryResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class SqlUiState {
    object Idle : SqlUiState()
    object Loading : SqlUiState()
    data class Success(val result: QueryResult) : SqlUiState()
    data class Error(val message: String) : SqlUiState()
}

class SqlViewModel(application: Application) : AndroidViewModel(application) {

    private val queryRepository = QueryRepository(ApiClient.queryApiService)

    private val _uiState = MutableStateFlow<SqlUiState>(SqlUiState.Idle)
    val uiState: StateFlow<SqlUiState> = _uiState

    private val _queryText = MutableStateFlow("SELECT *\nFROM STUDENT;")
    val queryText: StateFlow<String> = _queryText

    fun onQueryTextChange(newText: String) {
        _queryText.value = newText
    }

    fun executeQuery() {
        val query = _queryText.value
        if (query.isBlank()) return

        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = SqlUiState.Loading
            queryRepository.executeQuery(query)
                .onSuccess { result -> _uiState.value = SqlUiState.Success(result) }
                .onFailure { error -> _uiState.value = SqlUiState.Error(error.message ?: "Nepoznata greška") }
        }
    }

    fun clearQuery() {
        _queryText.value = ""
        _uiState.value = SqlUiState.Idle
    }

}
