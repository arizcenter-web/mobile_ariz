package com.inmobiliaria.app_ariz.feature.projects.ui.list

import com.inmobiliaria.app_ariz.core.common.AppError
import com.inmobiliaria.app_ariz.core.model.common.Currency
import com.inmobiliaria.app_ariz.core.model.project.ProjectFilters
import com.inmobiliaria.app_ariz.core.model.project.ProjectOriginFilter
import com.inmobiliaria.app_ariz.core.model.project.ProjectSortOrder
import com.inmobiliaria.app_ariz.core.model.project.ProjectStage
import com.inmobiliaria.app_ariz.core.model.project.ProjectSummary
import com.inmobiliaria.app_ariz.feature.projects.domain.usecase.ProjectsPageSize

/** Presupuestos máximos del directorio, los mismos del web. */
val BudgetOptions: List<Int?> = listOf(null, 50_000, 100_000, 200_000, 500_000)

data class ProjectListUiState(
    /** Filtros ya aplicados: son los que produjeron [items]. */
    val filters: ProjectFilters = ProjectFilters(),
    /** Texto de distrito que el usuario escribe; se aplica con la tecla de búsqueda. */
    val districtText: String = "",
    val items: List<ProjectSummary> = emptyList(),
    val total: Int = 0,
    val page: Int = 0,
    val isLoading: Boolean = true,
    val error: AppError? = null,
) {
    val totalPages: Int get() = ((total + ProjectsPageSize - 1) / ProjectsPageSize).coerceAtLeast(1)
}

sealed interface ProjectListAction {
    data class StageChanged(val value: ProjectStage?) : ProjectListAction
    data class DistrictChanged(val value: String) : ProjectListAction
    data object DistrictSubmitted : ProjectListAction
    data class OriginChanged(val value: ProjectOriginFilter?) : ProjectListAction
    data class CurrencyChanged(val value: Currency) : ProjectListAction
    data class BudgetChanged(val value: Int?) : ProjectListAction
    data class SortChanged(val value: ProjectSortOrder) : ProjectListAction
    data class GoToPage(val page: Int) : ProjectListAction
    data object Retry : ProjectListAction
}
