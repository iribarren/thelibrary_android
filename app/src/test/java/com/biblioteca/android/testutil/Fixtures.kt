package com.biblioteca.android.testutil

/**
 * Loads a captured backend response from `src/test/resources/fixtures/`.
 * Fixtures are real JSON shapes from the Symfony API so the contract (Layer 1)
 * tests assert against what the server actually returns, not guesses.
 */
fun fixture(name: String): String {
    val stream = object {}.javaClass.classLoader
        ?.getResourceAsStream("fixtures/$name")
        ?: error("Missing fixture: fixtures/$name")
    return stream.bufferedReader().use { it.readText() }
}
