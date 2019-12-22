package com.github.rhanjie.noticeboard.listeners

import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import com.github.rhanjie.noticeboard.utilities.cache.QuestType
import de.tr7zw.nbtapi.NBTItem
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryClickEvent

class UpdateQuestItemListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    fun onPlayerInventoryInteract(event: InventoryClickEvent) {
        val player = event.whoClicked as Player
        val inventory = player.inventory

        if (event.clickedInventory != inventory) {
            return
        }

        if (event.click != ClickType.RIGHT) {
            return
        }

        val slot = event.slot
        var item = event.currentItem
        if (item == null || item.type != Material.PAPER) {
            return
        }

        val activeQuests = UsefulMethods.getActiveQuests()

        val itemNbt = NBTItem(item)
        val questId = itemNbt.getInteger("quest_id")
        questId ?: return

        if (!activeQuests.containsKey(questId)) {
            return
        }

        val quest = activeQuests[questId]
        quest ?: return

        val questPlayerUuid = quest.playerUuid
        if (questPlayerUuid != player.uniqueId.toString()) {
            return
        }

        if (quest.type == QuestType.ITEM) {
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
        }

        quest.updateItemDescription(item!!)
        player.inventory.setItem(slot, item)
        event.isCancelled = true
    }
}