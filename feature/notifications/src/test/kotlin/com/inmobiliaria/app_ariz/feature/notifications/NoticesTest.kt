package com.inmobiliaria.app_ariz.feature.notifications

import com.inmobiliaria.app_ariz.core.common.AppResult
import com.inmobiliaria.app_ariz.feature.notifications.data.mapper.toDomain
import com.inmobiliaria.app_ariz.feature.notifications.data.remote.dto.NoticeDto
import com.inmobiliaria.app_ariz.feature.notifications.domain.model.UserNotice
import com.inmobiliaria.app_ariz.feature.notifications.domain.repository.NoticesRepository
import com.inmobiliaria.app_ariz.feature.notifications.domain.usecase.LoadNoticesUseCase
import com.inmobiliaria.app_ariz.feature.notifications.domain.usecase.NoticesPageSize
import com.inmobiliaria.app_ariz.feature.notifications.ui.bell.badgeText
import com.inmobiliaria.app_ariz.feature.notifications.ui.list.NoticesUiState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeRepository : NoticesRepository {
    var requestedLimit = 0
    override suspend fun list(limit: Int): AppResult<List<UserNotice>> = AppResult.Success(emptyList<UserNotice>()).also { requestedLimit = limit }
    override suspend fun unreadCount(): AppResult<Int> = AppResult.Success(0)
    override suspend fun markRead(id: String): AppResult<Unit> = AppResult.Success(Unit)
    override suspend fun markAllRead(): AppResult<Unit> = AppResult.Success(Unit)
}

class NoticesTest {

    @Test
    fun `un aviso con fecha de lectura esta leido`() {
        val read = NoticeDto(id = "1", readAt = "2026-11-21T10:00:00.000Z", createdAt = "2026-11-21T09:00:00.000Z").toDomain()
        val unread = NoticeDto(id = "2", createdAt = "2026-11-21T09:00:00.000Z").toDomain()
        assertTrue(read.isRead)
        assertFalse(unread.isRead)
        assertNotNull(unread.createdAtMillis)
    }

    @Test
    fun `una fecha ilegible no rompe el aviso`() {
        assertNull(NoticeDto(id = "1", createdAt = "ayer").toDomain().createdAtMillis)
    }

    @Test
    fun `el estado cuenta los avisos sin leer`() {
        val notices = listOf(
            UserNotice("1", "T", "a", "b", null, isRead = false, createdAtMillis = null),
            UserNotice("2", "T", "a", "b", null, isRead = true, createdAtMillis = null),
            UserNotice("3", "T", "a", "b", null, isRead = false, createdAtMillis = null),
        )
        assertEquals(2, NoticesUiState(notices = notices).unread)
    }

    @Test
    fun `la insignia muestra 9+ cuando hay mas de nueve`() {
        assertEquals("3", badgeText(3))
        assertEquals("9", badgeText(9))
        assertEquals("9+", badgeText(10))
    }

    @Test
    fun `se piden los avisos mas recientes de una pagina`() = runBlocking {
        val repository = FakeRepository()
        LoadNoticesUseCase(repository)()
        assertEquals(NoticesPageSize, repository.requestedLimit)
    }
}
