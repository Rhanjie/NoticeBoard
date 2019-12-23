package com.github.rhanjie.noticeboard.utilities.cache

import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import de.tr7zw.nbtapi.NBTItem
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.time.Duration
import java.time.LocalDateTime
import java.util.*
import kotlin.math.abs

enum class QuestType { ITEM, KILL }
class QuestModel constructor(
    val name: String,
    val desc: String?,
    val type: QuestType,
    val noticeBoardId: Int,
    val targets: MutableMap<String, Int>,
    val rewards: MutableMap<String, Int>) {

    var playerUuid = ""
    var expireTime: LocalDateTime? = null

    fun checkIfExpired(): Boolean {
        expireTime ?: return false

        return LocalDateTime.now().isAfter(expireTime)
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

        if (!checkIfExpired()) {
            val remainingTime = Duration.between(expireTime, LocalDateTime.now())
            val seconds = abs(remainingTime.seconds)
            val text = String.format("%d:%02d:%02d",
                seconds / 3600, (seconds % 3600) / 60, (seconds % 60))

            lore.add("${ChatColor.RED}Czas do wygaśnięcia: ${ChatColor.WHITE}${text}")
        }

        else lore.add("${ChatColor.RED}Spóźniłeś się! Zlecenie wygasło")

        data.lore = lore
        note.itemMeta = data
    }

    fun checkProgressAndFinish(player: Player, note: ItemStack): Boolean {
        val currentPlayerUuid = player.uniqueId.toString()
        if (currentPlayerUuid != playerUuid) {
            return false
        }

        if (checkIfExpired()) {
            player.sendMessage("${ChatColor.RED}Spóźniłeś się! Zlecenie wygasło...")

            return true
        }

        if (type == QuestType.ITEM) {
            UsefulMethods.updateItemQuestNoteNBT(this, player, note)
        }

        for (target in targets) {
            val itemName = target.key.toUpperCase()
            val amount = target.value

            val itemNbt = NBTItem(note)

            val progress = itemNbt.getInteger("quest_$itemName")
            progress ?: return false

            if (amount > progress) {
                return false
            }
        }

        if (type == QuestType.ITEM) {
            for (target in targets) {
                val itemName = target.key.toUpperCase()
                val amount = target.value

                val material: Material
                try { material = Material.valueOf(itemName) }
                catch (exception: IllegalArgumentException) {
                    Bukkit.getLogger().warning("[NoticeBoard] Cel jest nierozpoznanym przedmiotem! ($itemName)")

                    continue
                }

                val targetItem = ItemStack(material, amount)
                player.inventory.removeItem(targetItem)
            }
        }

        this.giveReward(player)

        player.sendMessage("${ChatColor.GREEN}Pomyślnie ukończyłeś zadanie ${ChatColor.GOLD}${name}${ChatColor.GREEN}!")

        return true
    }

    private fun giveReward(player: Player) {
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
                val world = player.world
                val location = player.location

                for (other in others) {
                    world.dropItem(location, other.value)
                }

                player.sendMessage("${ChatColor.RED}Twój ekwipunek jest przepełniony, a nagroda wypadła na ziemię!")
            }
        }
    }
}