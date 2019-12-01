package com.github.rhanjie.noticeboard.listeners

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryType
import org.bukkit.event.player.PlayerInteractEvent

class NoticeBoardClickListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onNoticeBoardClick(event: PlayerInteractEvent) {
        val player = event.player
        val block = event.clickedBlock

        if (block == null || block.type != Material.MAGENTA_STAINED_GLASS_PANE) {
            return
        }

        val inventory = Bukkit.createInventory(player, InventoryType.CHEST, "Tablica ogłoszeń")

        player.openInventory(inventory)
    }
}