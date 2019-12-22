package com.github.rhanjie.noticeboard.utilities.cache

import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import de.tr7zw.nbtapi.NBTItem
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.*

enum class QuestType { ITEM, KILL }
class QuestModel constructor(
    val name: String,
    val desc: String?,
    val type: QuestType,
    val noticeBoardId: Int,
    val targets: MutableMap<String, Int>,
    val rewards: MutableMap<String, Int>) {

    var playerUuid = ""
    fun addPlayer(uuid: String) {
        playerUuid = uuid
    }

    fun checkIfExpired(): Boolean {
        //TODO: Not important thing in current moment

        return false
    }

    fun updateItemDescription(note: ItemStack) {
        val data = note.itemMeta
        data ?: return

        val lore = mutableListOf<String>()

        if (desc != null) {
            val lines = UsefulMethods.splitLongDescriptionToLines(desc, " ")

            for (line in lines) {
                lore.add(line)
            }
        }

        when(type) {
            QuestType.ITEM -> lore.add("${ChatColor.GOLD}Zebrano:")
            QuestType.KILL -> lore.add("${ChatColor.GOLD}Zabito:")
        }

        for (target in targets) {
            val itemNbt = NBTItem(note)

            val currentAmount = itemNbt.getInteger("quest_${target.key}")
            currentAmount ?: continue

            lore.add("${ChatColor.WHITE}- ${ChatColor.GREEN}$currentAmount${ChatColor.WHITE}/" +
                    "${ChatColor.BLUE}${target.value} ${target.key.toLowerCase()}")
        }

        lore.add("${ChatColor.GOLD}Nagroda:")
        for (reward in rewards) {
            lore.add("${ChatColor.WHITE}- ${ChatColor.BLUE}${reward.value} ${reward.key.toLowerCase()}")
        }

        val player = Bukkit.getPlayer(UUID.fromString(playerUuid))
        if (player != null) {
            lore.add("${ChatColor.GOLD}Wykonawca: ${ChatColor.BLUE}${player.name}")
        }

        data.lore = lore
        note.itemMeta = data
    }

    fun checkProgressAndFinish(player: Player, note: ItemStack): Boolean {
        val currentPlayerUuid = player.uniqueId.toString()
        if (currentPlayerUuid != playerUuid) {
            return false
        }

        if (type == QuestType.ITEM) {
            UsefulMethods.updateItemQuestNoteNBT(this, player, note)
        }

        for (target in targets) {
            val itemName = target.key
            val amount = target.value

            val itemNbt = NBTItem(note)

            val progress = itemNbt.getInteger("quest_$itemName")
            progress ?: return false

            if (amount > progress) {
                return false
            }

            if (type == QuestType.ITEM) {
                val material: Material
                try { material = Material.valueOf(itemName) }
                catch (exception: IllegalArgumentException) {
                    Bukkit.getLogger().warning("[NoticeBoard] Cel jest nierozpoznanym przedmiotem! ($itemName)")

                    continue
                }

                val targetItem = ItemStack(material, amount)
                val others = player.inventory.removeItem(targetItem)
                if (others.isNotEmpty()) {
                    //TODO; The player didn't have enough resources! But this shouldn't happen
                }
            }
        }

        this.giveReward(player, note)
        return true
    }

    private fun giveReward(player: Player, note: ItemStack) {
        for (reward in rewards) {
            val itemName = reward.key
            val amount = reward.value

            val material: Material
            try { material = Material.valueOf(itemName) }
            catch (exception: IllegalArgumentException) {
                Bukkit.getLogger().warning("[NoticeBoard] Nagroda jest nierozpoznanym przedmiotem! ($itemName)")

                continue
            }

            val rewardItem = ItemStack(material, amount)
            val others = player.inventory.addItem(rewardItem)
            if (others.isNotEmpty()) {
                //TODO; Do something when inventory can't hold reward
            }
        }
    }
}