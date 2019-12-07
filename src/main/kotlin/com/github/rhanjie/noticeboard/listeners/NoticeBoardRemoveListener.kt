package com.github.rhanjie.noticeboard.listeners

import com.github.rhanjie.noticeboard.NoticeBoard
import com.github.rhanjie.noticeboard.utilities.cache.NoticeBoardModel
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.player.PlayerInteractEvent

class NoticeBoardRemoveListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onNoticeBoardClick(event: BlockBreakEvent) {
        if (!onValidate(event)) {
            return
        }

        val player = event.player
        if (!player.hasPermission("NoticeBoard.Admin.Remove")) {
            player.sendMessage("${ChatColor.RED}Nie masz uprawnień, aby zniszczyć tablicę ogłoszeń!")

            event.isCancelled = true
            return
        }

        //TODO: Remove notice board from database
        val location = event.block.location

        val noticeBoards = NoticeBoard.access.noticeBoards
        noticeBoards.remove(location)
    }

    private fun onValidate(event: BlockBreakEvent): Boolean {
        val block = event.block
        if (block.type != Material.MAGENTA_STAINED_GLASS_PANE) {
            return false
        }

        val noticeBoards = NoticeBoard.access.noticeBoards
        if (!noticeBoards.containsKey(block.location)) {
            return false
        }

        return true
    }
}