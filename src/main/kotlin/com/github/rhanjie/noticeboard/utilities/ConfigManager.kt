package com.github.rhanjie.mines.utilities

import com.github.rhanjie.noticeboard.NoticeBoard
import org.bukkit.Material
import java.io.File
import org.bukkit.configuration.file.FileConfiguration

class ConfigManager {
    companion object {
        private var config: FileConfiguration = NoticeBoard.access.config

        fun get(id: String): Any? {
            return config.get(id)
        }

        fun loadAll() {
            val dataFolder = NoticeBoard.access.dataFolder

            if (!dataFolder.exists())
                dataFolder.mkdir()

            this.createDefaultConfigIfNotExist()
        }

        private fun createDefaultConfigIfNotExist() {
            config.options().copyDefaults(true)

            val savableBlocks = listOf(
                Material.GRASS_BLOCK.name, Material.DIRT.name, Material.BEACON.name,
                Material.STONE.name, Material.GRANITE.name, Material.DIORITE.name, Material.ANDESITE.name,
                Material.SAND.name, Material.SANDSTONE.name, Material.WATER.name, Material.LAVA.name)

            config.addDefault("MySQL.Hostname", "localhost")
            config.addDefault("MySQL.Port", "3306")
            config.addDefault("MySQL.Database", "fabled_kingdoms")
            config.addDefault("MySQL.Username", "root")
            config.addDefault("MySQL.Password", "")

            NoticeBoard.access.saveConfig()
        }
    }
}