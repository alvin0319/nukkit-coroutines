package dev.minjae.nukkit

import org.powernukkitx.plugin.PluginBase
import kotlinx.coroutines.runBlocking

abstract class SuspendingPlugin : PluginBase() {

    open suspend fun onLoadAsync() {}

    open suspend fun onEnableAsync() {}

    open suspend fun onDisableAsync() {}

    final override fun onLoad() {
        runBlocking(nukkitDispatcher) {
            onLoadAsync()
        }
    }

    final override fun onEnable() {
        runBlocking(nukkitDispatcher) {
            onEnableAsync()
        }
    }

    final override fun onDisable() {
        runBlocking(nukkitDispatcher) {
            onDisableAsync()
        }
        if (nukkitCoroutineConfiguration.shutdownStrategy == _root_ide_package_.dev.minjae.nukkit.ShutdownStrategy.SCHEDULER) {
            nukkitCoroutineConfiguration.disposePluginSession()
        }
    }
}
