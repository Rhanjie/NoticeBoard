package com.github.rhanjie.noticeboard.listeners

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryOpenEvent

class UpdateItemQuestListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    fun onOrderTake(event: InventoryOpenEvent) {
        //TODO: Soon


    }
}