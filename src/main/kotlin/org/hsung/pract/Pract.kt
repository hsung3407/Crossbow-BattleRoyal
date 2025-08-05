package org.hsung.pract

import io.papermc.paper.command.brigadier.argument.ArgumentTypes.world
import org.bukkit.GameRule
import org.bukkit.plugin.java.JavaPlugin

class Pract : JavaPlugin() {

    override fun onEnable() {
        // Plugin startup logic
        val world = server.worlds.first()
        world.setGameRule(GameRule.KEEP_INVENTORY, true)
        world.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true)
        world.setGameRule(GameRule.NATURAL_REGENERATION, false)
        world.setGameRule(GameRule.DISABLE_PLAYER_MOVEMENT_CHECK, true)
        world.setGameRule(GameRule.DISABLE_ELYTRA_MOVEMENT_CHECK, true)

        server.pluginManager.registerEvents(MainListener(this), this)
    }

    override fun onDisable() {
        // Plugin shutdown logic
    }
}
