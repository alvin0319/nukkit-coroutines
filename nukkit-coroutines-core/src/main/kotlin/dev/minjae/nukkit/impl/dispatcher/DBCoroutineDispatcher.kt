package dev.minjae.nukkit.impl.dispatcher

import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import java.util.concurrent.Executors

/** Dispatcher backed by a virtual-thread-per-task executor. */
class DBCoroutineDispatcher : CoroutineDispatcher() {
    private val executor = Executors.newVirtualThreadPerTaskExecutor()

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        executor.execute(block)
    }

    internal fun shutdown() {
        executor.shutdown()
    }
}
