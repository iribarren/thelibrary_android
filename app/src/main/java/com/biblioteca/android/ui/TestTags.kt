package com.biblioteca.android.ui

/**
 * Stable identifiers shared between composables (`Modifier.testTag`) and the
 * Layer 2 UI-flow tests that mirror the Playwright specs. Keeping them in one
 * place makes the frontend↔Android parity mapping auditable.
 */
object TestTags {
    // Auth
    const val EMAIL_FIELD = "email_field"
    const val PASSWORD_FIELD = "password_field"
    const val PASSWORD_CONFIRM_FIELD = "password_confirm_field"
    const val SUBMIT_AUTH = "submit_auth"
    const val GO_TO_REGISTER = "go_to_register"
    const val GO_TO_LOGIN = "go_to_login"
    const val AUTH_ERROR = "auth_error"
    const val LOGOUT_BUTTON = "logout_button"

    // Home
    const val NEW_GAME_BUTTON = "new_game_button"
    const val MY_SESSIONS_BUTTON = "my_sessions_button"
    const val SESSION_CARD = "session_card"
    const val AUTHENTICATED_HEADER = "authenticated_header"
    const val GUEST_HEADER = "guest_header"

    // Prologue
    const val GENRE_SELECTOR = "genre_selector"
    const val EPOCH_SELECTOR = "epoch_selector"
    const val RANDOM_SETTING = "random_setting"
    const val CHARACTER_NAME = "character_name"
    const val CHARACTER_DESCRIPTION = "character_description"
    const val START_ADVENTURE = "start_adventure"

    // Chapter / Epilogue
    const val REVEAL_BOOK = "reveal_book"
    const val ROLL_BUTTON = "roll_button"
    const val ATTR_BODY = "attr_body"
    const val ATTR_MIND = "attr_mind"
    const val ATTR_SOCIAL = "attr_social"
    const val SUPPORT_TITLE_FIELD = "support_title_field"
    const val SUPPORT_TOGGLE = "support_toggle"
    const val ADVANCE_BUTTON = "advance_button"
    const val ROLL_RESULT = "roll_result"

    // Journal
    const val JOURNAL_FIELD = "journal_field"
    const val JOURNAL_SAVE = "journal_save"

    // Completed
    const val COMPLETED_SCREEN = "completed_screen"
    const val START_NEW_GAME = "start_new_game"
}
