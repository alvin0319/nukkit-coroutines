package dev.minjae.nukkit

import org.powernukkitx.event.Listener
import org.powernukkitx.plugin.Plugin
import kotlinx.coroutines.CoroutineScope
import kotlin.coroutines.CoroutineContext

interface CoroutineSession {
    val plugin: Plugin

    val scope: CoroutineScope

    val dispatcherNukkit: CoroutineContext

    val dispatcherAsync: CoroutineContext

    val dispatcherDB: CoroutineContext

    fun registerSuspendListener(listener: Listener)
}
