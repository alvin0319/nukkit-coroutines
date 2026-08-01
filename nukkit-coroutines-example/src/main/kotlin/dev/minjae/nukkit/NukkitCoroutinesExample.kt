package dev.minjae.nukkit

import org.powernukkitx.event.EventHandler
import org.powernukkitx.event.Listener
import org.powernukkitx.event.player.PlayerJoinEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Suppress("UNUSED")
class NukkitCoroutinesExample : SuspendingPlugin(), Listener {

    override suspend fun onEnableAsync() {
        launch {
            delay(20.ticks)
            logger.info("20 ticks have passed!")
        }
        launch(nukkitDispatcher) {
            logger.info("This code is running on " + Thread.currentThread().name + "(supposed to be main thread)")
        }
        launch(asyncDispatcher) {
            logger.info("This code is running on " + Thread.currentThread().name + "(supposed to be async thread)")
        }
        registerSuspendingEvents(this)
    }

    @EventHandler
    suspend fun onPlayerJoin(event: PlayerJoinEvent) {
        event.player.sendMessage("Welcome to the server! This message was sent from a suspending event handler.")

        delay(20.ticks)
        withContext(nukkitDispatcher) {
            event.player.sendMessage("This message was sent after a context switch back to the main thread.")
        }
    }
}