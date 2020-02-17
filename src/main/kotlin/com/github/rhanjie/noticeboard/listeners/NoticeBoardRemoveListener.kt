package com.github.rhanjie.noticeboard.listeners

import com.github.rhanjie.noticeboard.utilities.ConfigManager
import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import org.bukkit.ChatColor
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent

class NoticeBoardRemoveListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onNoticeBoardDestroy(event: BlockBreakEvent) {
        if (!onValidate(event)) {
            return
        }

        val player = event.player
        if (!player.hasPermission("NoticeBoard.Admin.Remove")) {
            player.sendMessage("${ChatColor.RED}Nie masz uprawnień, aby zniszczyć tablicę ogłoszeń!")

            event.isCancelled = true
            return
        }

        val location = event.block.location
        UsefulMethods.removeNoticeBoard(location)

        player.sendMessage("${ChatColor.GREEN}Usunąłeś tablicę ogłoszeń!")
    }

    private fun onValidate(event: BlockBreakEvent): Boolean {
        val block = event.block
        if (block.type != ConfigManager.noticeBoardBlock) {
            return false
        }

        val noticeBoards = UsefulMethods.getNoticeBoards()
        if (!noticeBoards.containsKey(block.location)) {
            return false
        }

        return true
    }
}