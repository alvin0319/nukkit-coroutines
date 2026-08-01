package dev.minjae.nukkit.impl.service

import org.powernukkitx.Server
import org.powernukkitx.event.Event
import org.powernukkitx.event.EventHandler
import org.powernukkitx.event.EventPriority
import org.powernukkitx.event.Listener
import org.powernukkitx.plugin.EventExecutor
import org.powernukkitx.plugin.Plugin
import org.powernukkitx.utils.EventException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import java.lang.reflect.Method
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.Continuation
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.intrinsics.suspendCoroutineUninterceptedOrReturn

class EventService(
    private val plugin: Plugin,
    private val scope: CoroutineScope,
    private val nukkitDispatcher: CoroutineContext,
    private val asyncDispatcher: CoroutineContext
) {
    private val suspendMethodCache = ConcurrentHashMap<Method, Boolean>()

    fun registerListener(listener: Listener) {
        val methods = mutableSetOf<Method>()
        methods.addAll(listener::class.java.methods)
        methods.addAll(listener::class.java.declaredMethods)

        for (method in methods) {
            if (method.isBridge || method.isSynthetic) continue
            if (!isSuspendMethod(method)) continue

            val eventHandler = method.getAnnotation(EventHandler::class.java)
            val eventClass = getEventParameter(method) ?: continue

            if (eventHandler != null) {
                registerSuspendingListener(
                    listener,
                    method,
                    eventClass,
                    eventHandler.priority,
                    eventHandler.ignoreCancelled
                )
            } else {
                registerSuspendingListener(
                    listener,
                    method,
                    eventClass,
                    EventPriority.NORMAL,
                    false
                )
            }
        }
    }

    private fun registerSuspendingListener(
        listener: Listener,
        method: Method,
        eventClass: Class<out Event>,
        priority: EventPriority,
        ignoreCancelled: Boolean
    ) {
        val executor = SuspendEventExecutor(method, scope, nukkitDispatcher)
        Server.getInstance().pluginManager.registerEvent(
            eventClass,
            listener,
            priority,
            executor,
            plugin,
            ignoreCancelled
        )
    }

    private fun isSuspendMethod(method: Method): Boolean {
        return suspendMethodCache.getOrPut(method) {
            method.parameterTypes.lastOrNull() == Continuation::class.java
        }
    }

    private fun getEventParameter(method: Method): Class<out Event>? {
        val paramTypes = method.parameterTypes
        if (paramTypes.size < 2) return null
        val firstParam = paramTypes[0]
        return if (Event::class.java.isAssignableFrom(firstParam)) {
            @Suppress("UNCHECKED_CAST")
            firstParam as Class<out Event>
        } else {
            null
        }
    }

    private class SuspendEventExecutor(
        private val method: Method,
        private val scope: CoroutineScope,
        private val nukkitDispatcher: CoroutineContext
    ) : EventExecutor {

        init {
            method.isAccessible = true
        }

        override fun execute(listener: Listener, event: Event) {
            scope.launch(nukkitDispatcher, CoroutineStart.UNDISPATCHED) {
                invokeSuspend(method, listener, event)
            }
        }

        private suspend fun invokeSuspend(method: Method, obj: Any, event: Event): Any? {
            return suspendCoroutineUninterceptedOrReturn { cont ->
                try {
                    method.invoke(obj, event, cont)
                } catch (e: Exception) {
                    throw EventException(e, "Error invoking suspend event handler")
                }
            }
        }
    }
}
