package com.github.rhanjie.noticeboard.commands

import com.github.rhanjie.noticeboard.NoticeBoard
import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import com.github.rhanjie.noticeboard.utilities.cache.NoticeBoardModel
import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

class CreateNoticeBoardCommand : CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (sender !is Player) {
            sender.sendMessage("${ChatColor.RED}Musisz być graczem, aby użyć tej komendy!")

            return false
        }

        if (!sender.hasPermission("NoticeBoard.Admin.Create")) {
            sender.sendMessage("${ChatColor.RED}Nie masz odpowiednich uprawnień, aby używać tej komendy!")

            return false
        }

        val ignoredMaterials = setOf(Material.AIR, Material.CAVE_AIR, Material.VOID_AIR,
            Material.GRASS, Material.CHORUS_FLOWER, Material.MAGENTA_STAINED_GLASS_PANE)
        val block = sender.getTargetBlock(ignoredMaterials, 10)
        val location = block.location
        location.y += 1

        val noticeBoards = NoticeBoard.access.noticeBoards
        if (noticeBoards.containsKey(location)) {
            sender.sendMessage("${ChatColor.RED}Na podanej pozycji juz istnieje tablica ogłoszeń!")

            return false
        }

        block.type = Material.MAGENTA_STAINED_GLASS_PANE

        //noticeBoards[block.location] = NoticeBoardModel(noticeBoards.size)
        UsefulMethods.addNoticeBoard(location)

        sender.sendMessage("${ChatColor.GREEN}Stworzyłeś tablicę ogłoszeń!")
        return true
    }
}