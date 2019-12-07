package com.github.rhanjie.noticeboard.utilities.cache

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
            data.setDisplayName("Testowe zadanie")
            data.lore = listOf("Cel: Zabij 10 zombie", "Nagroda: 5 DIAMONDS")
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