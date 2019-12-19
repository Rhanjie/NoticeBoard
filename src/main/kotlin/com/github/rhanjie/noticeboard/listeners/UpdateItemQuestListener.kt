package com.github.rhanjie.noticeboard.listeners

import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import com.github.rhanjie.noticeboard.utilities.cache.QuestType
import de.tr7zw.nbtapi.NBTItem
import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryOpenEvent

class UpdateItemQuestListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    fun onInventoryOpen(event: InventoryOpenEvent) {
        val player = event.player
        val inventory = player.inventory
        val questNotes = inventory.all(Material.PAPER)

        val activeQuests = UsefulMethods.getActiveQuests()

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

            if (quest.type != QuestType.ITEM) {
                continue
            }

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

            quest.updateItemDescription(item)
            player.inventory.setItem(slot.key, item)
        }
    }

    /*
        class PacketMapChunk(chunk: org.bukkit.Chunk) {
        private val chunk: Chunk = (chunk as CraftChunk).handle

        fun send(player: Player) {
           (player as CraftPlayer).handle.playerConnection.sendPacket(PacketPlayOutMapChunk(chunk, 20))
        }
    */
}