package dev.minjae.nukkit.impl

import org.powernukkitx.plugin.Plugin
import dev.minjae.nukkit.CoroutineSession
import dev.minjae.nukkit.NukkitCoroutine
import java.util.concurrent.ConcurrentHashMap

class NukkitCoroutineImpl : NukkitCoroutine {
    private val sessions = ConcurrentHashMap<Plugin, CoroutineSessionImpl>()

    override fun createCoroutineSession(plugin: Plugin): CoroutineSession {
        return sessions.computeIfAbsent(plugin) { CoroutineSessionImpl(it) }
    }

    override fun disposePluginSession(plugin: Plugin) {
        sessions.remove(plugin)?.disposePluginSession()
    }
}
