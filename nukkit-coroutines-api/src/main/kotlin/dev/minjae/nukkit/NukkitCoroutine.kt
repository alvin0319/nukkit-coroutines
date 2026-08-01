package dev.minjae.nukkit

import org.powernukkitx.plugin.Plugin

interface NukkitCoroutine {
    companion object {
        private var driver: String = "dev.minjae.nukkit.impl.NukkitCoroutineImpl"

        private val instance: NukkitCoroutine by lazy {
            try {
                Class.forName(driver).getDeclaredConstructor().newInstance() as NukkitCoroutine
            } catch (e: Exception) {
                throw RuntimeException("Failed to initialize NukkitCoroutine driver: $driver", e)
            }
        }

        fun setDriver(driverClass: String) {
            driver = driverClass
        }

        fun getCoroutineSession(plugin: Plugin): CoroutineSession {
            return instance.createCoroutineSession(plugin)
        }

        fun disable(plugin: Plugin) {
            instance.disposePluginSession(plugin)
        }
    }

    fun createCoroutineSession(plugin: Plugin): CoroutineSession

    fun disposePluginSession(plugin: Plugin)
}
