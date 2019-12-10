package com.github.rhanjie.noticeboard.utilities.cache

import com.github.rhanjie.noticeboard.utilities.ConfigManager
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta

class NoticeBoardModel constructor(val id: Int) {
    private val size = 27

    val orders = ArrayList<QuestModel>()
    val window: Inventory = Bukkit.createInventory(
        null, InventoryType.CHEST, "Tablica ogłoszeń")

    init {
        this.generateNewOrders()
    }

    fun getQuest(item: ItemStack): QuestModel? {
        return orders.find { it.item == item }
    }

    fun generateNewOrders() {
        for (i in 0..size) {
            val item = ItemStack(Material.PAPER, 1)
            val data = item.itemMeta as ItemMeta

            val config = ConfigManager.questConfiguration
            config ?: return

            val name = ConfigManager.getRandomQuestName()
            val type = config.getString("Quests.$name.type")

            data.setDisplayName("${ChatColor.BLUE}$name #$i")
            val lore = mutableListOf<String>()

            if (type == "item")
                lore.add("${ChatColor.GOLD}Zdobądź:")
            else if (type == "kill")
                lore.add("${ChatColor.GOLD}Zabij:")

            val targets = config.getConfigurationSection("Quests.$name.target")!!.getKeys(false)
            for (target in targets) {
                val rewardAmount = config.getInt("Quests.$name.target.$target")

                lore.add("- ${ChatColor.BLUE}$rewardAmount $target")
            }

            lore.add("${ChatColor.GOLD}Nagroda:")

            val rewardItems = config.getConfigurationSection("Quests.$name.reward")!!.getKeys(false)
            for (rewardType in rewardItems) {
                val rewardAmount = config.getInt("Quests.$name.reward.$rewardType")

                lore.add("- ${ChatColor.BLUE}$rewardAmount $rewardType")
            }

            data.lore = lore
            item.itemMeta = data

            orders.add(QuestModel(name, item))
            window.addItem(item)
        }
    }

    fun takeOrder(i: Int) {
        window.removeItem(orders[i].item)
        orders.removeAt(i)
    }

    fun takeOrder(item: ItemStack) {
        window.removeItem(item)

        val order = orders.find { it.item == item }
        orders.remove(order)
    }
}