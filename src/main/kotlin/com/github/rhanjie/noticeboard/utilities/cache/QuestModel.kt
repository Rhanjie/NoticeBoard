package com.github.rhanjie.noticeboard.utilities.cache

import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import de.tr7zw.nbtapi.NBTItem
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

enum class QuestType { ITEM, KILL }
class QuestModel constructor(
    val name: String,
    val type: QuestType,
    val targets: MutableMap<String, Int>,
    val rewards: MutableMap<String, Int>) {

    var playerUuid = ""
    fun addPlayer(uuid: String) {
        playerUuid = uuid
    }

    fun checkIfExpired() {
        //TODO: Not important thing in current moment
    }

    fun checkProgressAndFinish(player: Player, note: ItemStack): Boolean {
        val currentPlayerUuid = player.uniqueId.toString()
        if (currentPlayerUuid != playerUuid) {
            return false
        }

        //TODO: Update item nbt if quest type is 'ITEM'
        UsefulMethods.updateItemQuestNoteNBT(note)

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