package com.github.rhanjie.noticeboard.listeners

import com.github.rhanjie.noticeboard.NoticeBoard
import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import de.tr7zw.nbtapi.NBTItem
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent


class TakeOrderListener : Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    fun onOrderTake(event: InventoryClickEvent) {
        val entity = event.whoClicked
        if (entity !is Player) {
            return
        }

        val inventory = event.clickedInventory
        inventory ?: return

        val location = entity.getTargetBlock(null, 10).location
        val noticeBoards = NoticeBoard.access.noticeBoards
        if (!noticeBoards.containsKey(location)) {
            return
        }

        val noticeBoard = noticeBoards[location]!!
        if (event.clickedInventory != noticeBoard.window) {
            event.isCancelled = true
            return
        }

        //TODO: Check if the player has less quests than two

        if (entity.inventory.itemInMainHand.type != Material.AIR) {
            entity.sendMessage("${ChatColor.RED}Musisz mieć wolną rękę, aby podjąć się zlecenia!")

            event.isCancelled = true
            return
        }

        val item = event.currentItem
        if (item == null || item.type != Material.PAPER) {
            return
        }

        event.isCancelled = true
        inventory.remove(item)

        val data = item.itemMeta!!
        val lore = data.lore!!
        lore.add("${ChatColor.GOLD}Postęp: ${ChatColor.GOLD}0/10")
        lore.add("${ChatColor.GOLD}Wykonawca: ${ChatColor.BLUE}${entity.name}")

        data.lore = lore
        item.itemMeta = data

        val noticeBoardId = noticeBoard.id
        val playerUuid = entity.uniqueId.toString()
        val quest = noticeBoard.getQuest(event.slot)

        if (quest == null) {
            entity.sendMessage("${ChatColor.RED}Nie udało się zebrać zlecenia! Zgłoś ten błąd administratorowi!")

            return
        }

        val id = UsefulMethods.activateQuest(quest, noticeBoardId, playerUuid)
        if (id == -1) {
            entity.sendMessage("${ChatColor.RED}Nie udało się zebrać zlecenia! Zgłoś ten błąd administratorowi!")

            return
        }

        val itemNbt = NBTItem(item)
        itemNbt.setInteger("quest_id", id)
        itemNbt.setString("quest_name", quest.name)

        for (target in quest.targets) {
            itemNbt.setInteger("quest_${target.key}", id)
        }

        noticeBoard.takeOrder(event.slot)
        entity.inventory.setItemInMainHand(item)

        entity.sendMessage("${ChatColor.GREEN}Podjąłeś się zlecenia ${ChatColor.GOLD}${data.displayName}${ChatColor.GREEN}!")
    }
}