package com.github.rhanjie.noticeboard.listeners

import com.github.rhanjie.noticeboard.utilities.ConfigManager
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityExplodeEvent


class ExplosionProtectListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onExplosion(event: EntityExplodeEvent) {
        val blocks = event.blockList().toTypedArray()

        for (block in blocks) {
            if (block.type == ConfigManager.noticeBoardBlock) {
                event.blockList().remove(block)
            }
        }
    }
}