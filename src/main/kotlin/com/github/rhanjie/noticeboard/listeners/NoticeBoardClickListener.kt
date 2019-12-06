package com.github.rhanjie.noticeboard.listeners

import com.github.rhanjie.noticeboard.NoticeBoard
import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import com.github.rhanjie.noticeboard.utilities.cache.NoticeBoardModel
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryType
import org.bukkit.event.player.PlayerInteractEvent

class NoticeBoardClickListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onNoticeBoardClick(event: PlayerInteractEvent) {
        val noticeBoard = this.onValidate(event)
        noticeBoard ?: return

        val player = event.player
        player.openInventory(noticeBoard.window)
    }

    private fun onValidate(event: PlayerInteractEvent): NoticeBoardModel? {
        val block = event.clickedBlock
        if (block == null || block.type != Material.MAGENTA_STAINED_GLASS_PANE) {
            return null
        }

        val noticeBoards = NoticeBoard.access.noticeBoards
        if (!noticeBoards.containsKey(block.location)) {
            return null
        }

        /*if (!UsefulMethods.isThereNoticeBoard(block.location)) {
            return null
        }*/

        return noticeBoards[block.location]
    }
}