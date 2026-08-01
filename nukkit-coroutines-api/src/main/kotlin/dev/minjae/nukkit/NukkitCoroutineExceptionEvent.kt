package dev.minjae.nukkit

import org.powernukkitx.event.Event
import org.powernukkitx.event.HandlerList
import org.powernukkitx.plugin.Plugin

class NukkitCoroutineExceptionEvent(
    val plugin: Plugin,
    val exception: Throwable
) : Event() {
    companion object {
        @JvmStatic
        val handlers: HandlerList = HandlerList()
    }
}
