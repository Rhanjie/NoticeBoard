package com.github.rhanjie.noticeboard.utilities.cache

import com.github.rhanjie.noticeboard.utilities.ConfigManager
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta

class NoticeBoardModel constructor(val id: Int) {
    private val size = 27

    val orders = ArrayList<ItemStack>()
    val window: Inventory = Bukkit.createInventory(
        null, InventoryType.CHEST, "Tablica ogłoszeń")

    init {
        this.generateNewOrders()
    }

    fun generateNewOrders() {
        for (i in 0..size) {
            val item = ItemStack(Material.PAPER, 1)
            val data = item.itemMeta as ItemMeta

            //TODO: Rand quest and set information
            val name = ConfigManager.getRandomQuestName()
            val type = ConfigManager.questConfiguration!!.getString("Quests.$id.type")
            val target = ConfigManager.questConfiguration!!.getString("Quests.$id.target")
            val amount = ConfigManager.questConfiguration!!.getString("Quests.$id.amount")

            var description = ""
            if (type == "item")
                description = "Zdobądź "
            else if (type == "kill")
                description = "Zabij "

            description += "$target $amount"

            var rewardInfo = "Nagroda: "
            val rewardItems = ConfigManager.questConfiguration!!.getMapList("Quests.$id.amount") as Map<String, String>
            for (rewardItem in rewardItems) {
                rewardInfo += "${rewardItem.key} ${rewardItem.value}, "
            }

            data.setDisplayName(name)
            data.lore = listOf(description, rewardInfo)
            data.addEnchant(Enchantment.BINDING_CURSE, 3, false)

            item.itemMeta = data

            orders.add(item)
            window.addItem(item)
        }
    }

    public fun takeOrder(i: Int) {
        window.removeItem(orders[i])
        orders.removeAt(i)
    }

    public fun takeOrder(item: ItemStack) {
        window.removeItem(item)
        orders.remove(item)
    }
}