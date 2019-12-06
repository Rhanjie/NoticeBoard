package com.github.rhanjie.noticeboard.listeners

import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta

class TakeOrderListener : Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onOrderClick(event: InventoryClickEvent) {
        val item = event.currentItem

        //event.inventory

        if (item == null || item.type != Material.PAPER) {
            return
        }

        val player = event.whoClicked as Player
        val data = item.itemMeta as ItemMeta
        data.lore = listOf("Zabij Zombie", "0/10", "Wykonawca: ${player.name}")

        player.inventory.setItemInMainHand(item)

        event.currentItem = null
        event.isCancelled = true
    }
}