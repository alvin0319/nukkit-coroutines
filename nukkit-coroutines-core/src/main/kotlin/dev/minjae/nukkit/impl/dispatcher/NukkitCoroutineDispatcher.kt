package dev.minjae.nukkit.impl.dispatcher

import org.powernukkitx.Server
import org.powernukkitx.plugin.Plugin
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import kotlin.coroutines.CoroutineContext

/** Dispatcher that schedules work on the PowerNukkitX main thread. */
class NukkitCoroutineDispatcher(private val plugin: Plugin) : CoroutineDispatcher() {

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        if (!isDispatchNeeded(context)) {
            block.run()
        } else {
            Server.getInstance().scheduler.scheduleTask(plugin) {
                block.run()
            }
        }
    }

    override fun isDispatchNeeded(context: CoroutineContext): Boolean {
        return Thread.currentThread() != Server.getInstance().primaryThread
    }

    override fun toString(): String = "NukkitDispatcher"
}
