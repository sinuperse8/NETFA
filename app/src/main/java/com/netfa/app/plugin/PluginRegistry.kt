package com.netfa.app.plugin

class PluginRegistry {
    private val plugins = linkedMapOf<String, NetfaPlugin>()
    private val destinations = linkedMapOf<String, PluginDestination>()

    fun register(plugin: NetfaPlugin) {
        require(plugin.id.isNotBlank()) { "Plugin ID cannot be blank" }
        require(plugin.id !in plugins) { "Duplicate plugin ID: ${plugin.id}" }
        plugins[plugin.id] = plugin
        plugin.onRegister(object : PluginContext {
            override fun registerDestination(destination: PluginDestination) {
                require(destination.route !in destinations) {
                    "Duplicate plugin route: ${destination.route}"
                }
                destinations[destination.route] = destination
            }
        })
    }

    fun installedPlugins(): List<NetfaPlugin> = plugins.values.toList()
    fun destinations(): List<PluginDestination> = destinations.values.toList()
}
