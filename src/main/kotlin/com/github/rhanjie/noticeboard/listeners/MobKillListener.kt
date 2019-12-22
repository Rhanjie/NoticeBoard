package com.github.rhanjie.noticeboard.listeners

import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import com.github.rhanjie.noticeboard.utilities.cache.QuestType
import de.tr7zw.nbtapi.NBTItem
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDeathEvent

class MobKillListener : Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    fun onEntityDeath(event: EntityDeathEvent) {
        val deadEntity = event.entity
        val player = deadEntity.killer ?: return

        val activeQuests = UsefulMethods.getActiveQuests()

        val inventory = player.inventory
        val questNotes = inventory.all(Material.PAPER)

        for (slot in questNotes) {
            var item = slot.value

            val itemNbt = NBTItem(item)
            val questId = itemNbt.getInteger("quest_id")
            questId ?: continue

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

            val entityName = deadEntity.name.toUpperCase()
            val targets = quest.targets
            if (!targets.containsKey(entityName)) {
                continue
            }

            val amount = itemNbt.getInteger("quest_$entityName") + 1
            itemNbt.setInteger("quest_$entityName", amount)

            item = itemNbt.item

            quest.updateItemDescription(item)
            player.inventory.setItem(slot.key, item)
        }
    }
}