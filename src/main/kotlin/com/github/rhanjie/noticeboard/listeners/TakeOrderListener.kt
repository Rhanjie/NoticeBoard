package com.github.rhanjie.noticeboard.listeners

import com.github.rhanjie.noticeboard.NoticeBoard
import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import de.tr7zw.nbtapi.NBTItem
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryAction
import org.bukkit.event.inventory.InventoryClickEvent


class TakeOrderListener : Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    fun onOrderTake(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player ?: return
        val inventory = event.clickedInventory ?: return
        val action = event.action

        val noticeBoards = UsefulMethods.getNoticeBoards()
        for (element in noticeBoards) {
            val noticeBoard = element.value
            if (noticeBoard.window != inventory)
                continue

            if (action == InventoryAction.MOVE_TO_OTHER_INVENTORY) {
                event.isCancelled = true

                return
            }

            if (action != InventoryAction.PICKUP_ALL) {
                event.isCancelled = true

                return
            }


            val playerId = player.uniqueId.toString()
            if (!UsefulMethods.checkIfPlayerHasLessQuestsThanMax(playerId)) {
                player.sendMessage("${ChatColor.RED}Podjąłeś się już maksymalnej liczby zadań!")
                player.sendMessage("${ChatColor.RED}Wykonaj je albo poczekaj aż wygasną, aby wziąć nowe")

                event.isCancelled = true
                return
            }

            if (player.inventory.itemInMainHand.type != Material.AIR) {
                player.sendMessage("${ChatColor.RED}Musisz mieć wolną rękę, aby podjąć się zlecenia!")

                event.isCancelled = true
                return
            }

            var item = event.currentItem
            if (item == null || item.type != Material.PAPER) {
                return
            }

            event.isCancelled = true

            val noticeBoardId = noticeBoard.id
            val playerUuid = player.uniqueId.toString()
            val quest = noticeBoard.getQuest(event.slot)

            if (quest == null) {
                player.sendMessage("${ChatColor.RED}Nie udało się zebrać zlecenia! Zgłoś ten błąd administratorowi!")

                return
            }

            val id = UsefulMethods.activateQuest(quest, noticeBoardId, playerUuid)
            if (id == -1) {
                player.sendMessage("${ChatColor.RED}Nie udało się zebrać zlecenia! Zgłoś ten błąd administratorowi!")

                return
            }

            inventory.remove(item)

            val itemNbt = NBTItem(item)
            itemNbt.setInteger("quest_id", id)
            itemNbt.setString("quest_name", quest.name)

            for (target in quest.targets) {
                itemNbt.setInteger("quest_${target.key}", 0)
            }

            item = itemNbt.item

            quest.updateItemDescription(item)
            noticeBoard.takeOrder(event.slot)
            player.inventory.setItemInMainHand(item)

            player.sendMessage("${ChatColor.GREEN}Podjąłeś się zadania ${ChatColor.GOLD}${quest.name}${ChatColor.GREEN}!")

            return
        }
    }
}