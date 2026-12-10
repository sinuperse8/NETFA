package com.netfa.app.plugin

/**
 * Phase 1 extension contract. Plugins are compiled into the app for now.
 * Arbitrary external code loading is intentionally not supported yet.
 */
interface NetfaPlugin {
    val id: String
    val displayName: String
    val version: Int
    fun onRegister(context: PluginContext)
}

interface PluginContext {
    fun registerDestination(destination: PluginDestination)
}

data class PluginDestination(
    val route: String,
    val title: String,
    val description: String
)
