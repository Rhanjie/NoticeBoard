package com.github.rhanjie.noticeboard.utilities.cache

import com.github.rhanjie.noticeboard.NoticeBoard
import com.github.rhanjie.noticeboard.utilities.ConfigManager
import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import de.tr7zw.nbtapi.NBTItem
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import java.sql.ResultSet
import java.sql.SQLException
import java.time.LocalDateTime

class NoticeBoardModel constructor(val id: Int, private val size: Int) {
    private val orders = mutableMapOf<Int, QuestModel>()
    val window: Inventory = Bukkit.createInventory(
        null, InventoryType.CHEST, "${ChatColor.GOLD}Tablica ogłoszeń")

    init {
        this.generateNewOrders()
    }

    fun getQuest(slot: Int): QuestModel? {
        if (!orders.containsKey(slot)) {
            return null
        }

        return orders[slot]
    }

    fun generateNewOrders() {
        orders.clear()
        window.clear()

        val freeSlots = (0 until window.size).toMutableList()
        for (i in 0..size) {
            val item = ItemStack(Material.PAPER, 1)
            val data = item.itemMeta as ItemMeta

            val config = ConfigManager.questConfiguration
            config ?: return

            val name = ConfigManager.getRandomQuestName()
            val quest = UsefulMethods.getQuestFromConfig(id, name)
            quest ?: return

            data.setDisplayName("${ChatColor.BLUE}${quest.name} #$i")
            val lore = mutableListOf<String>()

            if (quest.desc != null) {
                val lines = UsefulMethods.splitLongDescriptionToLines(quest.desc, " ")

                for (line in lines) {
                    lore.add(line)
                }
            }

            when(quest.type) {
                QuestType.ITEM -> lore.add("${ChatColor.GOLD}Zdobądź:")
                QuestType.KILL -> lore.add("${ChatColor.GOLD}Zabij:")
            }

            for (target in quest.targets) {
                lore.add("- ${ChatColor.BLUE}${target.value} ${target.key.toLowerCase()}")
            }

            lore.add("${ChatColor.GOLD}Nagroda:")
            for (reward in quest.rewards) {
                lore.add("- ${ChatColor.BLUE}${reward.value} ${reward.key.toLowerCase()}")
            }

            val mainConfig = NoticeBoard.access.config
            val expireTime = mainConfig.getInt("NoticeBoard.QuestExpireTime")

            lore.add("${ChatColor.RED}Czas do wygaśnięcia: ${ChatColor.WHITE}$expireTime godziny")

            data.lore = lore
            item.itemMeta = data

            val randomSlot = freeSlots.random()
            orders[randomSlot] = quest

            window.setItem(randomSlot, item)
            freeSlots.remove(randomSlot)
        }
    }

    fun takeOrder(i: Int) {
        window.getItem(i)?.type = Material.AIR
        orders.remove(i)
    }
}