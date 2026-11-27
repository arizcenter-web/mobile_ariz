package com.inmobiliaria.app_ariz.feature.home

import com.inmobiliaria.app_ariz.feature.home.domain.model.WelcomePrompt
import com.inmobiliaria.app_ariz.feature.home.domain.model.nextWelcomePrompt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WelcomePromptTest {

    @Test
    fun `primero se ofrece publicar, despues Rewards y luego nada`() {
        assertEquals(WelcomePrompt.PROPERTY, nextWelcomePrompt(emptySet()))
        assertEquals(WelcomePrompt.REWARDS, nextWelcomePrompt(setOf(WelcomePrompt.PROPERTY)))
        assertNull(nextWelcomePrompt(setOf(WelcomePrompt.PROPERTY, WelcomePrompt.REWARDS)))
    }
}
