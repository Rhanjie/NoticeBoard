package com.github.rhanjie.noticeboard.listeners

import com.github.rhanjie.noticeboard.NoticeBoard
import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import com.github.rhanjie.noticeboard.utilities.cache.QuestType
import de.tr7zw.nbtapi.NBTItem
import org.bukkit.Material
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
        val player = deadEntity.killer as? Player ?: return

        val activeQuests = NoticeBoard.access.activeQuests

        val inventory = player.inventory
        val questNotes = inventory.all(Material.PAPER)
        for (slot in questNotes) {
            val item = slot.value

            val itemNbt = NBTItem(item)
            val questId = itemNbt.getInteger("quest_id")

            if (!activeQuests.containsKey(questId)) {
                continue
            }

            val quest = activeQuests[questId]
            val questPlayerUuid = quest!!.playerUuid
            if (questPlayerUuid != player.uniqueId.toString()) {
                continue
            }

            if (quest.type != QuestType.KILL) {
                continue
            }

            val entityType = deadEntity.type.toString()
            val targets = quest.targets
            if (targets.containsKey(entityType)) {
                continue
            }

            val amount = itemNbt.getInteger("quest_$entityType") + 1
            itemNbt.setInteger("quest_$entityType", amount)

            UsefulMethods.updateItemDescription(item, quest, amount)
        }
    }
}