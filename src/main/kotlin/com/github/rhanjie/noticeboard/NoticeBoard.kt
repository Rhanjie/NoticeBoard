package com.github.rhanjie.noticeboard

import com.github.rhanjie.noticeboard.commands.CreateNoticeBoardCommand
import com.github.rhanjie.noticeboard.commands.PluginCommands
import com.github.rhanjie.noticeboard.listeners.NoticeBoardClickListener
import org.bukkit.plugin.java.JavaPlugin

class NoticeBoard : JavaPlugin() {
    companion object {
        lateinit var access: NoticeBoard
        lateinit var version: String
    }

    override fun onEnable() {
        access = this
        version = "1.0-SNAPSHOT"

        this.registerCommands()
        this.registerListeners()
    }

    private fun registerCommands() {
        this.getCommand("nb")!!.setExecutor(PluginCommands())
        this.getCommand("stworztablice")!!.setExecutor(CreateNoticeBoardCommand())
    }

    private fun registerListeners() {
        val manager = this.server.pluginManager

        manager.registerEvents(NoticeBoardClickListener(), this)
    }
}