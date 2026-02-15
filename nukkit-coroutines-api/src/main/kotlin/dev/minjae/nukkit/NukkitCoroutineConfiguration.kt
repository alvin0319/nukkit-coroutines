package dev.minjae.nukkit

interface NukkitCoroutineConfiguration {
    var shutdownStrategy: ShutdownStrategy

    fun disposePluginSession()
}

enum class ShutdownStrategy {
    SCHEDULER,
    MANUAL
}
