package com.github.rhanjie.noticeboard.utilities.cache

import org.bukkit.Bukkit
import org.bukkit.inventory.ItemStack

class QuestModel constructor(val item: ItemStack) {
    fun updateProgress(amount: Int) {
        val data = item.itemMeta
        data ?: return

        data.setDisplayName("Test $amount")

        item.itemMeta = data

        Bukkit.getLogger().warning(" updateProgress ${item.itemMeta?.displayName}")

        //TODO: Doesn't work
    }
}