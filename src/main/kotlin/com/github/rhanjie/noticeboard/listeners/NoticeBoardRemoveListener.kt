package com.github.rhanjie.noticeboard.listeners

import com.github.rhanjie.noticeboard.NoticeBoard
import com.github.rhanjie.noticeboard.utilities.UsefulMethods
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

        val location = event.block.location
        UsefulMethods.removeNoticeBoard(location)

        player.sendMessage("${ChatColor.GREEN}Usunąłeś tablicę ogłoszeń!")
    }

    private fun onValidate(event: BlockBreakEvent): Boolean {
        val block = event.block
        if (block.type != Material.INFESTED_CHISELED_STONE_BRICKS) {
            return false
        }

        val noticeBoards = UsefulMethods.getNoticeBoards()
        if (!noticeBoards.containsKey(block.location)) {
            return false
        }

        return true
    }
}