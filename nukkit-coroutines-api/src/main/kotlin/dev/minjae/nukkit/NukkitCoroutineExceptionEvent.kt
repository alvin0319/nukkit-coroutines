package dev.minjae.nukkit

import cn.nukkit.event.Event
import cn.nukkit.event.HandlerList
import cn.nukkit.plugin.Plugin

class NukkitCoroutineExceptionEvent(
    val plugin: Plugin,
    val exception: Throwable
) : Event() {
    companion object {
        @JvmStatic
        val handlers: HandlerList = HandlerList()
    }
}
