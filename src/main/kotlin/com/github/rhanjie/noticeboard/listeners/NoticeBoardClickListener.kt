package com.github.rhanjie.noticeboard.listeners

import com.github.rhanjie.noticeboard.NoticeBoard
import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import com.github.rhanjie.noticeboard.utilities.cache.NoticeBoardModel
import com.github.rhanjie.noticeboard.utilities.cache.QuestType
import de.tr7zw.nbtapi.NBTItem
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack

class NoticeBoardClickListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onNoticeBoardClick(event: PlayerInteractEvent) {
        val noticeBoard = this.onValidate(event)
        noticeBoard ?: return

        if (event.hand == EquipmentSlot.OFF_HAND) {
            return
        }

        val player = event.player
        var item = event.item
        if (item == null || item.type != Material.PAPER) {
            player.openInventory(noticeBoard.window)

            return
        }

        else if (item.type == Material.PAPER) {
            val itemNbt = NBTItem(item)
            val questId = itemNbt.getInteger("quest_id")
            questId ?: return

            val activeQuests = UsefulMethods.getActiveQuests()
            if (!activeQuests.containsKey(questId)) {
                return
            }

            val quest = activeQuests[questId]
            quest ?: return

            if (noticeBoard.id != quest.noticeBoardId) {
                player.sendMessage("${ChatColor.RED}Zlecenie nie było wystawione na tej tablicy ogłoszeń!")

                return
            }

            if (quest.type == QuestType.ITEM) {
                val inventory = player.inventory

                val targets = quest.targets
                for (target in targets) {
                    val material = Material.valueOf(target.key)

                    var sum = 0
                    val foundItems = inventory.all(material)
                    for (foundItem in foundItems) {
                        sum += foundItem.value.amount
                    }

                    itemNbt.setInteger("quest_${target.key}", sum)
                }

                item = itemNbt.item
                item ?: return
            }

            val isFinished = quest.checkProgressAndFinish(player, item)
            if (!isFinished) {
                player.sendMessage("${ChatColor.RED}Nie spełniłeś wszystkich warunków, aby ukończyć to zadanie!")

                quest.updateItemDescription(item)
                player.inventory.setItemInMainHand(item)

                return
            }

            UsefulMethods.removeActiveQuest(questId)
            player.inventory.setItemInMainHand(ItemStack(Material.AIR))

            player.sendMessage("${ChatColor.GREEN}Pomyślnie ukończyłeś zadanie ${ChatColor.GOLD}${quest.name}${ChatColor.GREEN}!")
        }
    }

    private fun onValidate(event: PlayerInteractEvent): NoticeBoardModel? {
        if (event.action != Action.RIGHT_CLICK_BLOCK) {
            return null
        }

        val block = event.clickedBlock
        if (block == null || block.type != Material.MAGENTA_STAINED_GLASS_PANE) {
            return null
        }

        val noticeBoards = UsefulMethods.getNoticeBoards()
        if (!noticeBoards.containsKey(block.location)) {
            return null
        }

        return noticeBoards[block.location]
    }
}