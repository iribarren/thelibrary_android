package com.biblioteca.android.ui.navigation

import com.biblioteca.android.domain.model.GamePhase

/** Navigation destinations. Phase screens are shared across the phases that map to them. */
object Routes {
    const val HOME = "home"
    const val PROLOGUE = "prologue"
    const val CHAPTER = "chapter"
    const val EPILOGUE = "epilogue"
    const val COMPLETED = "completed"
}

/**
 * Maps the API's current phase to its destination route — navigation is driven
 * exclusively by `current_phase`, never inferred client-side. Mirrors the
 * frontend's `navigateToPhase` (useNavigation.js).
 */
object PhaseRouter {
    fun routeFor(phase: GamePhase): String = when (phase) {
        GamePhase.PROLOGUE -> Routes.PROLOGUE
        GamePhase.CHAPTER_1, GamePhase.CHAPTER_2, GamePhase.CHAPTER_3 -> Routes.CHAPTER
        GamePhase.EPILOGUE_BOOK,
        GamePhase.EPILOGUE_ACTION_1,
        GamePhase.EPILOGUE_ACTION_2,
        GamePhase.EPILOGUE_ACTION_3,
        GamePhase.EPILOGUE_FINAL,
        -> Routes.EPILOGUE
        GamePhase.COMPLETED -> Routes.COMPLETED
    }
}
