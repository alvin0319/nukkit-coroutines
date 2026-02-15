package dev.minjae.nukkit.impl.dispatcher

import cn.nukkit.Server
import cn.nukkit.plugin.Plugin
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import kotlin.coroutines.CoroutineContext

/** Dispatcher that runs tasks on PowerNukkitX async worker threads. */
class AsyncCoroutineDispatcher(private val plugin: Plugin) : CoroutineDispatcher() {

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        Server.getInstance().scheduler.scheduleTask(plugin, {
            block.run()
        }, true)
    }

    override fun toString(): String = "AsyncDispatcher"
}
