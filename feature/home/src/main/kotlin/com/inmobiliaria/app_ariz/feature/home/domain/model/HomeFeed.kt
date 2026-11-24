package com.inmobiliaria.app_ariz.feature.home.domain.model

import com.inmobiliaria.app_ariz.core.model.project.ProjectSummary
import com.inmobiliaria.app_ariz.core.model.property.PropertySummary

/** Las tres filas del inicio: proyectos de Ariz, propiedades recientes y proyectos destacados de agentes. */
data class HomeFeed(
    val arizProjects: List<ProjectSummary>,
    val featuredProperties: List<PropertySummary>,
    val featuredProjects: List<ProjectSummary>,
)
