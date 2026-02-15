package dev.minjae.nukkit

import cn.nukkit.event.Listener
import cn.nukkit.plugin.Plugin
import dev.minjae.nukkit.nukkitDispatcher
import dev.minjae.nukkit.scope
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Coroutine settings for this plugin session (for example shutdown strategy). */
val Plugin.nukkitCoroutineConfiguration: NukkitCoroutineConfiguration
    get() = NukkitCoroutine.getCoroutineSession(this) as NukkitCoroutineConfiguration

/** Dispatcher bound to the PowerNukkitX main thread for this plugin. */
val Plugin.nukkitDispatcher: CoroutineContext
    get() = NukkitCoroutine.getCoroutineSession(this).dispatcherNukkit

/**
 * Background dispatcher backed by the server scheduler's async workers.
 *
 * Use this for I/O or other work that should not run on the main thread.
 */
val Plugin.asyncDispatcher: CoroutineContext
    get() = NukkitCoroutine.getCoroutineSession(this).dispatcherAsync

/**
 * Background dispatcher backed by virtual threads.
 *
 * Primarily intended for database calls and other blocking I/O.
 */
val Plugin.dbDispatcher: CoroutineContext
    get() = NukkitCoroutine.getCoroutineSession(this).dispatcherDB

/**
 * Coroutine scope managed by this plugin's coroutine session.
 *
 * Usually you should call [launch] instead of using this scope directly.
 */
val Plugin.scope: CoroutineScope
    get() = NukkitCoroutine.getCoroutineSession(this).scope

/**
 * Launches a coroutine in this plugin's scope.
 *
 * Default context is [nukkitDispatcher]. If the session is already inactive,
 * this returns a standalone inactive [Job].
 */
fun Plugin.launch(
    context: CoroutineContext = nukkitDispatcher,
    start: CoroutineStart = CoroutineStart.DEFAULT,
    block: suspend CoroutineScope.() -> Unit
): Job {
    if (!scope.isActive) {
        return Job()
    }
    return scope.launch(context, start, block)
}

/**
 * Registers a listener and wires any `suspend` event handlers.
 *
 * Suspend handlers start on the main thread. If they do blocking work, move
 * that part to [asyncDispatcher] or [dbDispatcher].
 */
fun Plugin.registerSuspendingEvents(listener: Listener) {
    NukkitCoroutine.getCoroutineSession(this).registerSuspendListener(listener)
}

/**
 * Converts ticks to a delay value in milliseconds.
 *
 * This is an approximation of server timing, not a strict guarantee.
 */
val Int.ticks: Long
    get() = this * 50L - 25L
