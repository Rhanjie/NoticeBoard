package com.github.rhanjie.noticeboard

import com.comphenix.protocol.PacketType
import com.comphenix.protocol.ProtocolLibrary
import com.comphenix.protocol.events.PacketAdapter
import com.comphenix.protocol.events.PacketEvent
import com.comphenix.protocol.wrappers.EnumWrappers
import com.github.rhanjie.noticeboard.commands.CreateNoticeBoardCommand
import com.github.rhanjie.noticeboard.commands.PluginCommands
import com.github.rhanjie.noticeboard.listeners.*
import com.github.rhanjie.noticeboard.utilities.ConfigManager
import com.github.rhanjie.noticeboard.utilities.UsefulMethods
import com.github.rhanjie.noticeboard.utilities.cache.NoticeBoardModel
import com.github.rhanjie.noticeboard.utilities.cache.QuestModel
import com.github.rhanjie.noticeboard.utilities.database.DatabaseManager
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.plugin.java.JavaPlugin
import java.util.*


class NoticeBoard : JavaPlugin() {
    companion object {
        lateinit var access: NoticeBoard
        lateinit var version: String
    }

    lateinit var databaseManager: DatabaseManager
        private set

    var noticeBoards = mutableMapOf<Location, NoticeBoardModel>()
    var activeQuests = mutableMapOf<Int, QuestModel>()

    override fun onEnable() {
        access = this
        version = "1.0-SNAPSHOT"

        ConfigManager.loadAll()

        this.initMySQL()
        this.registerCommands()
        this.registerListeners()

        this.saveNoticeBoardsToCache()
        this.saveActiveQuestsToCache()

        ProtocolLibrary.getProtocolManager().addPacketListener(object:PacketAdapter(this, PacketType.Play.Client.CLIENT_COMMAND) {
            override fun onPacketReceiving(event: PacketEvent){
                if (event.packet.clientCommands.read(0) == EnumWrappers.ClientCommand.OPEN_INVENTORY_ACHIEVEMENT) {
                    val player = event.player

                    //TODO: Update quest notes
                    player.sendMessage("ProtocolLibrary onPacketReceiving")
                }

                event.player.sendMessage("ProtocolLibrary packetEvent")
            }
        })

        ProtocolLibrary.getProtocolManager().addPacketListener(
            object : PacketAdapter(this, PacketType.Play.Client.CHAT) {
                override fun onPacketReceiving(event: PacketEvent) {
                    val packet = event.packet
                    val message = packet.strings.read(0)
                    event.player.sendMessage("ProtocolLibrary [TEST] packetEvent! '$message'")
                }
            }
        )

        val minute = 1200L.toInt()
        this.server.scheduler.scheduleSyncRepeatingTask(this, {
            Bukkit.getLogger().info("[NoticeBoard] Sprawdzam, czy moge odswiezyc zlecenia w tablicy ogloszen!")

            for (noticeBoard in noticeBoards.values) {
                noticeBoard.checkIfOrdersShouldBeRegenerated()
            }

            for (quest in activeQuests.values) {
                quest.checkIfExpired()
            }
        }, (minute * 15).toLong(), (minute * 15).toLong())
    }

    private fun initMySQL() {
        if (!this.isDatabaseDriverAvailable()) {
            System.err.println("[NoticeBoard] Sterownik JDBC jest niedostępny!")
            this.server.pluginManager.disablePlugin(this)

            return
        }

        if (!this.connectToDatabase()) {
            System.err.println("[NoticeBoard] Nie można połączyć się z bazą danych!")
            this.pluginLoader.disablePlugin(this)

            return
        }

        val createNoticeBoardsListTable =
            "CREATE TABLE IF NOT EXISTS notice_boards(id INT AUTO_INCREMENT NOT NULL PRIMARY KEY, " +
             "world_uuid VARCHAR(100) NOT NULL, pos_x INT NOT NULL, pos_y INT NOT NULL, pos_z INT NOT NULL) " +
             "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"

        databaseManager.updateQuery().setQuery(createNoticeBoardsListTable)!!.execute()

        val createNoticeBoardQuestsListTable =
            "CREATE TABLE IF NOT EXISTS notice_board_quests(id INT AUTO_INCREMENT NOT NULL PRIMARY KEY, " +
            "name VARCHAR(50) NOT NULL, notice_board_id INT NOT NULL, owner_id VARCHAR(100) NOT NULL, " +
            "created_at DATETIME NOT NULL, remove_at DATETIME NOT NULL, " +
            "FOREIGN KEY(notice_board_id) REFERENCES notice_boards(id)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"

        databaseManager.updateQuery().setQuery(createNoticeBoardQuestsListTable)!!.execute()
    }

    private fun registerCommands() {
        this.getCommand("nb")!!.setExecutor(PluginCommands())
        this.getCommand("stworztablice")!!.setExecutor(CreateNoticeBoardCommand())
    }

    private fun registerListeners() {
        val manager = this.server.pluginManager

        manager.registerEvents(NoticeBoardClickListener(), this)
        manager.registerEvents(NoticeBoardRemoveListener(), this)
        manager.registerEvents(TakeOrderListener(), this)
        manager.registerEvents(UpdateItemQuestListener(), this)
        manager.registerEvents(MobKillListener(), this)
    }

    private fun isDatabaseDriverAvailable(): Boolean {
        return try {
            Class.forName("com.mysql.jdbc.Driver")

            true
        }

        catch (exception: ClassNotFoundException) {
            exception.printStackTrace()

            Bukkit.getPluginManager().disablePlugin(this)
            false
        }
    }

    private fun connectToDatabase(): Boolean {
        val hostname = config.getString("MySQL.Hostname")
        val port = config.getString("MySQL.Port")
        val database = config.getString("MySQL.Database")
        val username = config.getString("MySQL.Username")
        val password = config.getString("MySQL.Password")

        if (hostname == null || port == null || database == null || username == null || password == null) {
            Bukkit.getPluginManager().disablePlugin(this)

            return false

        }

        val connectionString = "jdbc:mysql://$hostname:$port/$database"
        databaseManager = DatabaseManager(connectionString, username, password)

        return true
    }

    private fun saveNoticeBoardsToCache() {
        val data = UsefulMethods.getAllNoticeBoardsFromDatabase()
        data?: return

        while(data.next()) {
            val id = data.getInt("id")
            val x = data.getInt("pos_x").toDouble()
            val y = data.getInt("pos_y").toDouble()
            val z = data.getInt("pos_z").toDouble()

            val uuid = data.getString("world_uuid")
            val world = Bukkit.getWorld(UUID.fromString(uuid))

            val location = Location(world, x, y, z)
            if (noticeBoards.containsKey(location)) {
                Bukkit.getLogger().warning("[NoticeBoard] Znaleziono zdublowane " +
                        "obiekty tablicy ogłoszeń w bazie danych!!")

                continue
            }

            noticeBoards[location] = NoticeBoardModel(id)
        }
    }

    private fun saveActiveQuestsToCache() {
        val data = UsefulMethods.getAllActiveQuestsFromDatabase()
        data?: return

        while(data.next()) {
            val id = data.getInt("id")
            val noticeBoardId = data.getInt("notice_board_id")
            val name = data.getString("name")
            val playerUuid = data.getString("owner_id")

            if (activeQuests.containsKey(id)) {
                Bukkit.getLogger().warning("[NoticeBoard] Znaleziono zdublowane zadania w bazie danych!!")

                continue
            }

            val quest = UsefulMethods.getQuestFromConfig(noticeBoardId, name)
            if (quest == null) {
                Bukkit.getLogger().severe("[NoticeBoard] Wczytano z bazy danych zadanie, " +
                        "które nie jest zdefiniowane w pliku konfiguracyjnym!")

                continue
            }

            quest.addPlayer(playerUuid)
            activeQuests[id] = quest
        }
    }
}