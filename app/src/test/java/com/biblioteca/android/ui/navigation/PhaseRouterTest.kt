package com.biblioteca.android.ui.navigation

import com.biblioteca.android.domain.model.GamePhase
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Encodes the core of session-resume parity: reloading mid-game must route the
 * player back to the screen for their `current_phase`. Every phase maps to
 * exactly one destination, mirroring the frontend's phase→route table.
 */
class PhaseRouterTest {

    @Test
    fun `prologue routes to prologue`() {
        assertEquals(Routes.PROLOGUE, PhaseRouter.routeFor(GamePhase.PROLOGUE))
    }

    @Test
    fun `all chapter phases route to the chapter screen`() {
        listOf(GamePhase.CHAPTER_1, GamePhase.CHAPTER_2, GamePhase.CHAPTER_3).forEach {
            assertEquals(Routes.CHAPTER, PhaseRouter.routeFor(it))
        }
    }

    @Test
    fun `all epilogue phases route to the epilogue screen`() {
        listOf(
            GamePhase.EPILOGUE_BOOK,
            GamePhase.EPILOGUE_ACTION_1,
            GamePhase.EPILOGUE_ACTION_2,
            GamePhase.EPILOGUE_ACTION_3,
            GamePhase.EPILOGUE_FINAL,
        ).forEach {
            assertEquals(Routes.EPILOGUE, PhaseRouter.routeFor(it))
        }
    }

    @Test
    fun `completed routes to completed`() {
        assertEquals(Routes.COMPLETED, PhaseRouter.routeFor(GamePhase.COMPLETED))
    }

    @Test
    fun `every phase has a destination`() {
        GamePhase.entries.forEach { phase ->
            // Must not throw — exhaustive mapping.
            PhaseRouter.routeFor(phase)
        }
    }

    @Test
    fun `unknown phase value falls back to prologue`() {
        assertEquals(GamePhase.PROLOGUE, GamePhase.fromValue("something_new"))
        assertEquals(GamePhase.PROLOGUE, GamePhase.fromValue(null))
    }
}
