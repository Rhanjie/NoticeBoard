package com.github.rhanjie.noticeboard.listeners

import com.github.rhanjie.noticeboard.NoticeBoard
import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryMoveItemEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta

class TakeOrderListener : Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onOrderClick(event: InventoryClickEvent) {
        /*val item = event.currentItem

        if (item == null || item.type != Material.PAPER) {
            return
        }

        val player = event.whoClicked as Player
        val data = item.itemMeta as ItemMeta
        data.lore = listOf("Zabij Zombie", "0/10", "Wykonawca: ${player.name}")

        player.inventory.setItemInMainHand(item)

        event.currentItem = null
        event.isCancelled = true*/

        val item = ItemStack(Material.STONE, 1)
        val data = item.itemMeta as ItemMeta
        data.lore = listOf("Zabij Zombie", "0/10", "Wykonawca: ${ChatColor.GREEN}test")

        (event.whoClicked as Player).inventory.setItemInMainHand(item)
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public fun onOrderTake(event: InventoryMoveItemEvent) {
        val holder = event.destination.holder
        if (holder !is Player) {
            return
        }

        val location = holder.getTargetBlock(null, 10).location
        val noticeBoards = NoticeBoard.access.noticeBoards

        if (!noticeBoards.containsKey(location)) {
            return
        }

        val item = event.item
        if (item.type != Material.PAPER) {
            return
        }

        item.itemMeta?.lore?.add("Wykonawca: ${holder.name}")

        val noticeBoardId = noticeBoards[location]!!.id
        val playerUuid = holder.uniqueId.toString()

        noticeBoards[location]!!.takeOrder(item)
        UsefulMethods.addQuest(noticeBoardId, playerUuid)
    }
}