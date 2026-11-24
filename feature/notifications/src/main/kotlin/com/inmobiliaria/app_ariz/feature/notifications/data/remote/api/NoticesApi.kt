package com.inmobiliaria.app_ariz.feature.notifications.data.remote.api

import com.inmobiliaria.app_ariz.feature.notifications.data.remote.dto.NoticeDto
import com.inmobiliaria.app_ariz.feature.notifications.data.remote.dto.UnreadCountDto
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Avisos del usuario con sesión (`notifications` en el backend). */
internal interface NoticesApi {
    @GET("notifications")
    suspend fun list(@Query("limit") limit: Int): List<NoticeDto>

    @GET("notifications/unread-count")
    suspend fun unreadCount(): UnreadCountDto

    @PATCH("notifications/{id}/read")
    suspend fun markRead(@Path("id") id: String): ResponseBody

    @POST("notifications/read-all")
    suspend fun markAllRead(): ResponseBody
}
