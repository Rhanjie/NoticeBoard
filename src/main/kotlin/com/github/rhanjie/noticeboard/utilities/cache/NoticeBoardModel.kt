package com.github.rhanjie.noticeboard.utilities.cache

import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta

class NoticeBoardModel {
    val SIZE = 27

    var orders = ArrayList<ItemStack>()

    init {
        this.generateNewOrders()
    }

    public fun generateNewOrders() {
        for (i in 0..SIZE) {
            val item = ItemStack(Material.PAPER, 1)
            val data = item.itemMeta as ItemMeta

            //TODO: Rand quest and set information
            data.setDisplayName("Testowe zadanie")
            data.lore = listOf("Cel: Zabij 10 zombie", "Nagroda: 5 DIAMONDS")
            data.addEnchant(Enchantment.BINDING_CURSE, 3, false)

            item.itemMeta = data
            orders.add(item)
        }
    }

    public fun takeOrder(i: Int) {
        orders.removeAt(i)
    }
}