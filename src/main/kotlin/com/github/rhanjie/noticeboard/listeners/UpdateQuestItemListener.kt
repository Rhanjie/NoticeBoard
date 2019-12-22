package com.github.rhanjie.noticeboard.listeners

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent

class UpdateQuestItemListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    fun onPlayerInventoryInteract(event: InventoryClickEvent) {
        val player = event.whoClicked as Player

        //TODO: Update quest note
        player.sendMessage("InventoryInteractEvent")
    }
}