package com.github.rhanjie.noticeboard.listeners

import com.github.rhanjie.noticeboard.NoticeBoard
import com.github.rhanjie.noticeboard.utilities.cache.NoticeBoardModel
import de.tr7zw.nbtapi.NBTItem
import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent

class NoticeBoardClickListener: Listener {
    @EventHandler(priority = EventPriority.NORMAL)
    public fun onNoticeBoardClick(event: PlayerInteractEvent) {
        val noticeBoard = this.onValidate(event)

        noticeBoard ?: return

        val player = event.player
        val item = event.item
        if (item == null || item.type != Material.PAPER) {
            player.openInventory(noticeBoard.window)

            return
        }

        val activeQuests = NoticeBoard.access.activeQuests

        if (item.type == Material.PAPER) {
            val itemNbt = NBTItem(item)
            val questId = itemNbt.getInteger("quest_id")

            player.sendMessage("[DEBUG] Id Questa: '$questId'")

            if (!activeQuests.containsKey(questId)) {
                return
            }

            val quest = activeQuests[questId]

            //TODO: Check if player completed quest
        }
    }

    private fun onValidate(event: PlayerInteractEvent): NoticeBoardModel? {
        if (event.action != Action.RIGHT_CLICK_BLOCK) {
            return null
        }

        val block = event.clickedBlock
        if (block == null || block.type != Material.MAGENTA_STAINED_GLASS_PANE) {
            return null
        }

        val noticeBoards = NoticeBoard.access.noticeBoards
        if (!noticeBoards.containsKey(block.location)) {
            return null
        }

        return noticeBoards[block.location]
    }
}