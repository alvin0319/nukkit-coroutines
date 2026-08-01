package dev.minjae.nukkit.impl

import org.powernukkitx.Server
import org.powernukkitx.event.Listener
import org.powernukkitx.plugin.Plugin
import dev.minjae.nukkit.CoroutineSession
import dev.minjae.nukkit.NukkitCoroutineConfiguration
import dev.minjae.nukkit.NukkitCoroutineExceptionEvent
import dev.minjae.nukkit.ShutdownStrategy
import dev.minjae.nukkit.impl.dispatcher.AsyncCoroutineDispatcher
import dev.minjae.nukkit.impl.dispatcher.DBCoroutineDispatcher
import dev.minjae.nukkit.impl.dispatcher.NukkitCoroutineDispatcher
import dev.minjae.nukkit.impl.service.EventService
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob

class CoroutineSessionImpl(override val plugin: Plugin) : CoroutineSession, NukkitCoroutineConfiguration {

    override var shutdownStrategy: ShutdownStrategy = ShutdownStrategy.SCHEDULER

    override val dispatcherNukkit: CoroutineContext =
        NukkitCoroutineDispatcher(plugin)

    override val dispatcherAsync: CoroutineContext =
        AsyncCoroutineDispatcher(plugin)

    override val dispatcherDB: CoroutineContext =
        DBCoroutineDispatcher()

    private val exceptionHandler = CoroutineExceptionHandler { _, exception ->
        Server.getInstance().scheduler.scheduleTask(plugin) {
            val exceptionEvent = NukkitCoroutineExceptionEvent(plugin, exception)
            Server.getInstance().pluginManager.callEvent(exceptionEvent)
            plugin.logger.error("Coroutine exception in plugin ${plugin.description.name}", exception)
        }
    }

    override val scope: CoroutineScope = CoroutineScope(exceptionHandler + SupervisorJob() + dispatcherNukkit)

    private val eventService: EventService by lazy {
        EventService(plugin, scope, dispatcherNukkit, dispatcherAsync)
    }

    override fun registerSuspendListener(listener: Listener) {
        eventService.registerListener(listener)
    }

    override fun disposePluginSession() {
        if (scope.coroutineContext[Job]?.isActive == true) {
            scope.coroutineContext[Job]?.cancel()
        }
        if (dispatcherDB is DBCoroutineDispatcher) {
            dispatcherDB.shutdown()
        }
    }
}
