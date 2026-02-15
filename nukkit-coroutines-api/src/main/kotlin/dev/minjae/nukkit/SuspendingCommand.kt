package dev.minjae.nukkit

import cn.nukkit.command.Command
import cn.nukkit.command.CommandSender
import cn.nukkit.command.tree.ParamList
import cn.nukkit.command.utils.CommandLogger
import cn.nukkit.plugin.Plugin
import cn.nukkit.utils.TextFormat

abstract class SuspendingCommand @JvmOverloads constructor(
    protected val plugin: Plugin,
    name: String,
    description: String = "",
    usageMessage: String = "",
    aliases: Array<String> = emptyArray()
) : Command(name, description, usageMessage, aliases) {

    final override fun execute(sender: CommandSender, commandLabel: String, args: Array<out String>): Boolean {
        plugin.launch(plugin.nukkitDispatcher) {
            try {
                executeAsync(sender, commandLabel, args)
            } catch (e: Exception) {
                plugin.logger.error("Error executing command $commandLabel", e)
                sender.sendMessage("${TextFormat.RED}An error occurred while executing the command.")
            }
        }
        return true
    }

    final override fun execute(
        sender: CommandSender,
        commandLabel: String,
        result: Map.Entry<String, ParamList>,
        log: CommandLogger
    ): Int {
        plugin.launch(plugin.nukkitDispatcher) {
            try {
                executeAsync(sender, commandLabel, result)
            } catch (e: Exception) {
                plugin.logger.error("Error executing command $commandLabel", e)
                sender.sendMessage("${TextFormat.RED}An error occurred while executing the command.")
            }
        }
        return 1
    }

    open suspend fun executeAsync(sender: CommandSender, commandLabel: String, args: Array<out String>) {
    }

    open suspend fun executeAsync(
        sender: CommandSender,
        commandLabel: String,
        result: Map.Entry<String, ParamList>
    ) {
    }
}