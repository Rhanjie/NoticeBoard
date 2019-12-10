package com.github.rhanjie.noticeboard.utilities

import com.github.rhanjie.noticeboard.NoticeBoard
import com.sun.javafx.animation.TickCalculation.sub
import org.bukkit.Bukkit
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.configuration.file.YamlConfiguration
import java.io.File


class ConfigManager {
    companion object {
        private var config: FileConfiguration = NoticeBoard.access.config
        private var questsFile: File? = null
        var questConfiguration: YamlConfiguration? = null
        lateinit var quests: ArrayList<String>


        fun get(id: String): Any? {
            return config.get(id)
        }

        fun loadAll() {
            val dataFolder = NoticeBoard.access.dataFolder

            if (!dataFolder.exists())
                dataFolder.mkdir()

            this.createDefaultConfigIfNotExist()

            questsFile = File(dataFolder.absolutePath, "quests.yml")
            questConfiguration = YamlConfiguration.loadConfiguration(questsFile!!)
            questConfiguration!!.options().copyDefaults(true)

            //TODO: Only for tests
            questConfiguration!!.addDefault("Quests.TestZlecenia.type", "item")
            questConfiguration!!.addDefault("Quests.TestZlecenia.target", mapOf(
                "STONE" to 10,
                "DIRT" to 5
            ))
            questConfiguration!!.addDefault("Quests.TestZlecenia.reward", mapOf(
                "GRASS_BLOCK" to 10,
                "STONE" to 5,
                "DIAMOND" to 100
            ))

            questConfiguration!!.save(questsFile!!)

            quests = ArrayList()
            val section = questConfiguration!!.getConfigurationSection("Quests")
            val keys: Set<String> = section!!.getKeys(false)
            for (key in keys) {
                Bukkit.getLogger().info("[NoticeBoard] Wczytano quest o nazwie: '$key'")

                quests.add(key)
            }
        }

        private fun createDefaultConfigIfNotExist() {
            config.options().copyDefaults(true)

            config.addDefault("MySQL.Hostname", "localhost")
            config.addDefault("MySQL.Port", "3306")
            config.addDefault("MySQL.Database", "fabled_kingdoms")
            config.addDefault("MySQL.Username", "root")
            config.addDefault("MySQL.Password", "")

            NoticeBoard.access.saveConfig()
        }

        fun getRandomQuestName(): String {
            return quests.random()
        }
    }
}