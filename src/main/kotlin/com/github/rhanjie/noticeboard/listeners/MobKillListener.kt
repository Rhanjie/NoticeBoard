package com.github.rhanjie.noticeboard.listeners

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDeathEvent
import org.bukkit.event.inventory.InventoryClickEvent

class MobKillListener : Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    fun onOrderTake(event: EntityDeathEvent) {
        val deadEntity = event.entity
        val player = deadEntity.killer
        if (player !is Player)
            return


        player.sendMessage("Zabiłeś: ${deadEntity.type}")
    }
}