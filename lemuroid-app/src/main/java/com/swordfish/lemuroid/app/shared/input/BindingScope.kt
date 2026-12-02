package com.swordfish.lemuroid.app.shared.input

import java.io.Serializable

/**
 * Where a controller mapping applies. A running game resolves its mapping from the most specific
 * scope that has one: [Game], then [System], then [Global] (the controller-wide mapping from the
 * main settings), then the device defaults.
 */
sealed class BindingScope : Serializable {
    /** Preference key suffix appended to the controller's base binding key. */
    abstract val keySuffix: String

    /** The next, less specific scope this one inherits from, or null for [Global]. */
    abstract val parent: BindingScope?

    object Global : BindingScope() {
        private fun readResolve(): Any = Global

        override val keySuffix = ""
        override val parent: BindingScope? = null
    }

    data class System(val systemId: String) : BindingScope() {
        override val keySuffix = "_system_$systemId"
        override val parent: BindingScope = Global
    }

    data class Game(val systemId: String, val gameId: Int) : BindingScope() {
        override val keySuffix = "_game_$gameId"
        override val parent: BindingScope = System(systemId)
    }

    /** This scope followed by every scope it falls back to, most specific first. */
    fun chain(): List<BindingScope> = generateSequence(this) { it.parent }.toList()
}
