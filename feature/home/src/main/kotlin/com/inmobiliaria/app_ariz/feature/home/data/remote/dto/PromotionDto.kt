package com.inmobiliaria.app_ariz.feature.home.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class PromotionDto(val id: String, val title: String = "", val imageUrl: String)
