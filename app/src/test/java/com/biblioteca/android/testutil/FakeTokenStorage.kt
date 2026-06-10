package com.biblioteca.android.testutil

import com.biblioteca.android.data.auth.TokenStorage

/** In-memory [TokenStorage] for JVM tests (no Keystore / Android dependency). */
class FakeTokenStorage(
    private var access: String? = null,
    private var refresh: String? = null,
) : TokenStorage {
    var clearCount = 0
        private set

    override fun accessToken(): String? = access
    override fun refreshToken(): String? = refresh

    override fun save(accessToken: String?, refreshToken: String?) {
        if (accessToken != null) access = accessToken
        if (refreshToken != null) refresh = refreshToken
    }

    override fun clear() {
        access = null
        refresh = null
        clearCount++
    }
}
