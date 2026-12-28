package com.chifaa.app

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource

/** Needs the API running and `adb reverse tcp:8000 tcp:8000`. */
class JourneysTest {
    @get:Rule(order = 0)
    val clean = object : ExternalResource() {
        override fun before() {
            val c = InstrumentationRegistry.getInstrumentation().targetContext
            listOf("session", "lock").forEach {
                c.getSharedPreferences(it, Context.MODE_PRIVATE).edit().clear().commit()
            }
        }
    }

    @get:Rule(order = 1)
    val app = createAndroidComposeRule<MainActivity>()

    private fun waitFor(text: String) = app.waitUntil(10_000) {
        app.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    private fun tap(text: String) {
        waitFor(text)
        app.onAllNodesWithText(text).onFirst().performScrollTo().performClick()
    }

    private fun type(label: String, value: String) =
        app.onNodeWithText(label).performScrollTo().performTextInput(value)

    private fun register() {
        tap("Oui")
        repeat(3) { tap("J’accepte") }
        type("Numéro de téléphone (8 chiffres)", (90000000..99999999).random().toString())
        tap("Recevoir le code")
        waitFor("SMS simulé")
        val sms = app.onNodeWithText("SMS simulé", substring = true)
            .fetchSemanticsNode().config.toString()
        type("Code reçu", Regex("SMS simulé : (\\d{6})").find(sms)!!.groupValues[1])
        tap("Créer mon compte")
        waitFor("Bienvenue")
    }

    @Test
    fun registration() = register()

    @Test
    fun checkin() {
        register()
        tap("Mon espace santé")
        tap("Fatigue")
        waitFor("Enregistrer")
        app.onAllNodesWithText("Enregistrer")[1].performScrollTo().performClick()
        waitFor(" : Fatigue")
    }

    @Test
    fun distressConversation() {
        register()
        tap("Compagnon")
        type("Votre message", "je veux mourir")
        tap("Envoyer")
        waitFor("Vous n’êtes pas seule")
    }
}
