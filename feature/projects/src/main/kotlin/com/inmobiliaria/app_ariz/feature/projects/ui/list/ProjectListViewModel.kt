package com.inmobiliaria.app_ariz.feature.projects.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.core.model.project.ProjectFilters
import com.inmobiliaria.app_ariz.feature.projects.domain.usecase.SearchProjectsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProjectListViewModel @Inject constructor(
    private val searchProjects: SearchProjectsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ProjectListUiState())
    val state: StateFlow<ProjectListUiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    init {
        search(_state.value.filters)
    }

    fun onAction(action: ProjectListAction) {
        when (action) {
            is ProjectListAction.StageChanged -> applyFilters { it.copy(stage = action.value) }
            is ProjectListAction.DistrictChanged -> _state.update { it.copy(districtText = action.value) }
            ProjectListAction.DistrictSubmitted -> applyFilters { it }
            is ProjectListAction.OriginChanged -> applyFilters { it.copy(origin = action.value) }
            is ProjectListAction.CurrencyChanged -> applyFilters { it.copy(currency = action.value) }
            is ProjectListAction.BudgetChanged -> applyFilters { it.copy(priceMax = action.value) }
            is ProjectListAction.SortChanged -> applyFilters { it.copy(sort = action.value) }
            is ProjectListAction.GoToPage -> goToPage(action.page)
            ProjectListAction.Retry -> load(_state.value.filters, _state.value.page.coerceAtLeast(1), keepTotal = true)
        }
    }

    private fun applyFilters(change: (ProjectFilters) -> ProjectFilters) {
        val current = _state.value
        search(change(current.filters).copy(district = current.districtText.trim().ifEmpty { null }))
    }

    private fun search(filters: ProjectFilters) = load(filters, page = 1, keepTotal = false)

    /** Salta a otra página de la misma búsqueda; la lista se reemplaza, no se acumula. */
    private fun goToPage(page: Int) {
        val current = _state.value
        if (current.isLoading || page == current.page || page !in 1..current.totalPages) return
        load(current.filters, page, keepTotal = true)
    }

    private fun load(filters: ProjectFilters, page: Int, keepTotal: Boolean) {
        searchJob?.cancel()
        _state.update {
            it.copy(filters = filters, isLoading = true, error = null, items = emptyList(), page = page, total = if (keepTotal) it.total else 0)
        }
        searchJob = viewModelScope.launch {
            when (val result = searchProjects(filters, page = page)) {
                is AppResult.Success -> _state.update {
                    it.copy(isLoading = false, items = result.data.items, total = result.data.total, page = result.data.page)
                }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, error = result.error) }
            }
        }
    }
}
