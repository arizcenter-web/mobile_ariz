package com.inmobiliaria.app_ariz.feature.agents.ui.directory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.agents.domain.model.Advisor
import com.inmobiliaria.app_ariz.feature.agents.domain.model.AdvisorsPageSize
import com.inmobiliaria.app_ariz.feature.agents.domain.repository.AgentsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdvisorsUiState(
    val search: String = "",
    val department: String = "",
    val items: List<Advisor> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val isLoading: Boolean = true,
    val error: AppError? = null,
) {
    val totalPages: Int get() = ((total + AdvisorsPageSize - 1) / AdvisorsPageSize).coerceAtLeast(1)
}

@HiltViewModel
class AdvisorsViewModel @Inject constructor(private val repository: AgentsRepository) : ViewModel() {
    private val _state = MutableStateFlow(AdvisorsUiState())
    val state: StateFlow<AdvisorsUiState> = _state.asStateFlow()

    private var request: Job? = null

    init {
        search()
    }

    fun onSearchChange(value: String) = _state.update { it.copy(search = value.take(80)) }

    fun onDepartmentChange(value: String) = _state.update { it.copy(department = value.take(80)) }

    /** Vuelve a la primera página con lo escrito. */
    fun search() = load(page = 1)

    /** Salta a una página (1..totalPages); reemplaza la lista, no la acumula. */
    fun goToPage(page: Int) {
        val current = _state.value
        if (!current.isLoading && page in 1..current.totalPages && page != current.page) load(page)
    }

    private fun load(page: Int) {
        request?.cancel()
        _state.update { it.copy(isLoading = true, error = null) }
        request = viewModelScope.launch {
            val current = _state.value
            when (val result = repository.directory(current.search, current.department, page)) {
                is AppResult.Success -> _state.update {
                    it.copy(
                        items = result.data.items,
                        total = result.data.total,
                        page = page,
                        isLoading = false,
                    )
                }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }
}
