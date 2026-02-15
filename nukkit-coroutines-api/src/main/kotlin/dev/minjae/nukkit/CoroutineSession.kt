package dev.minjae.nukkit

import cn.nukkit.event.Listener
import cn.nukkit.plugin.Plugin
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
