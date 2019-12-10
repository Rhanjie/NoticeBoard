package com.github.rhanjie.noticeboard.utilities.cache

import org.bukkit.Bukkit
import org.bukkit.inventory.ItemStack

class QuestModel constructor(val id: Int, val name: String) {
    var playerUuid = ""

    fun addPlayer(uuid: String) {
        playerUuid = uuid
    }
}