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

    private val orders = ArrayList<ItemStack>()
    val window: Inventory = Bukkit.createInventory(
        null, InventoryType.CHEST, "Tablica ogłoszeń")

    init {
        this.generateNewOrders()
    }

    fun generateNewOrders() {
        for (i in 0..size) {
            val item = ItemStack(Material.PAPER, 1)
            val data = item.itemMeta as ItemMeta

            val config = ConfigManager.questConfiguration
            config ?: return

            val name = ConfigManager.getRandomQuestName()
            val type = config.getString("Quests.$name.type")
            val target = config.getString("Quests.$name.target")
            val amount = config.getString("Quests.$name.amount")

            data.setDisplayName("${ChatColor.GOLD}$name #$i")

            var description = "${ChatColor.AQUA}"
            if (type == "item")
                description += "Zdobądź "
            else if (type == "kill")
                description += "Zabij "

            description += "$amount $target!"

            val lore = mutableListOf<String>()

            lore.add(description)
            lore.add("${ChatColor.WHITE}Nagroda: ${ChatColor.GREEN}")

            val rewardItems = config.getConfigurationSection("Quests.$name.reward")!!.getKeys(false)
            for (rewardType in rewardItems) {
                val rewardAmount = config.getInt("Quests.$name.reward.$rewardType")

                lore.add("- ${ChatColor.GREEN}$rewardAmount $rewardType")
            }

            data.lore = lore
            item.itemMeta = data

            orders.add(item)
            window.addItem(item)
        }
    }

    fun takeOrder(i: Int) {
        window.removeItem(orders[i])
        orders.removeAt(i)
    }

    fun takeOrder(item: ItemStack) {
        window.removeItem(item)
        orders.remove(item)
    }
}