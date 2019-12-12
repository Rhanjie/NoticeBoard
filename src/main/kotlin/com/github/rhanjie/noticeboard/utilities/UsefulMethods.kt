package com.github.rhanjie.noticeboard.utilities

import com.github.rhanjie.noticeboard.utilities.database.UpdateQuery
import com.github.rhanjie.noticeboard.NoticeBoard
import com.github.rhanjie.noticeboard.utilities.cache.NoticeBoardModel
import com.github.rhanjie.noticeboard.utilities.cache.QuestModel
import com.github.rhanjie.noticeboard.utilities.cache.QuestType
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.Location
import org.bukkit.inventory.ItemStack
import java.sql.ResultSet

class UsefulMethods {
    companion object {
        private val plugin = NoticeBoard.access
        private val databaseManager = plugin.databaseManager

        fun addNoticeBoard(location: Location): Boolean {
            location.world ?: return false

            val query = databaseManager.updateQuery() as UpdateQuery
            val preparedStatement = query.setQuery(
                "INSERT INTO notice_boards (world_uuid, pos_x, pos_y, pos_z) " +
                "VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE world_uuid = world_uuid;")

            preparedStatement ?: return false

            val uuid: String = location.world?.uid.toString()
            preparedStatement.setString(1, uuid)
            preparedStatement.setInt(2, location.blockX)
            preparedStatement.setInt(3, location.blockY)
            preparedStatement.setInt(4, location.blockZ)

            query.execute()

            val resultSet = preparedStatement.generatedKeys
            if (resultSet.next()) {
                Bukkit.getLogger().severe("Nie udało się zarejestrować tablicy ogłoszeń w bazie danych!")

                return false
            }

            val noticeBoards = plugin.noticeBoards

            val id = resultSet.getInt("id")
            noticeBoards[location] = NoticeBoardModel(id)

            return true
        }

        fun activateQuest(quest: QuestModel, noticeBoardId: Int, playerUUID: String): Int {
            val query = databaseManager.updateQuery() as UpdateQuery
            val preparedStatement = query.setQuery(
                "INSERT INTO notice_board_quests (notice_board_id, name, owner_id, created_at, remove_at) " +
                        "VALUES (?, ?, ?, now(), now()) ON DUPLICATE KEY UPDATE owner_id = owner_id;")

            preparedStatement ?: return -1

            preparedStatement.setString(1, quest.name)
            preparedStatement.setInt(2, noticeBoardId)
            preparedStatement.setString(3, playerUUID)
            //TODO: Set lifetime
            //preparedStatement.setTimestamp(3, )

            query.execute()

            val resultSet = preparedStatement.generatedKeys
            if (resultSet.next()) {
                Bukkit.getLogger().severe("Nie udało się zarejestrować zadania w bazie danych!")

                return -1
            }

            val activeQuests = plugin.activeQuests

            val id = resultSet.getInt("id")
            activeQuests[id] = quest

            return id
        }

        fun removeNoticeBoard(location: Location) {
            val query = databaseManager.updateQuery() as UpdateQuery
            val preparedStatement = query.setQuery(
                "DELETE FROM notice_boards WHERE world_uuid = ? AND pos_x = ? AND pos_y = ? AND pos_z = ?;")

            val uuid: String = location.world?.uid.toString()

            preparedStatement ?: return
            preparedStatement.setString(1, uuid)
            preparedStatement.setInt(2, location.blockX)
            preparedStatement.setInt(3, location.blockY)
            preparedStatement.setInt(4, location.blockZ)

            query.execute()

            plugin.noticeBoards.remove(location)
        }

        fun removeActiveQuest(id: Int) {
            val query = databaseManager.updateQuery() as UpdateQuery
            val preparedStatement = query.setQuery(
                "DELETE FROM notice_board_quests WHERE id = ?")

            preparedStatement ?: return
            preparedStatement.setInt(1, id)

            query.execute()

            plugin.activeQuests.remove(id)
        }

        fun getActiveQuests(): MutableMap<Int, QuestModel> {
            return plugin.activeQuests
        }

        fun getNoticeBoards(): MutableMap<Location, NoticeBoardModel> {
            return plugin.noticeBoards
        }

        fun getAllNoticeBoardsFromDatabase(): ResultSet? {
            val query = databaseManager.selectQuery()
            query.setQuery("SELECT * FROM notice_boards;")
            query.execute()

            return query.resultSet
        }

        fun getAllActiveQuestsFromDatabase(): ResultSet? {
            val query = databaseManager.selectQuery()
            query.setQuery("SELECT * FROM notice_board_quests;")
            query.execute()

            return query.resultSet
        }

        fun getQuestFromConfig(name: String): QuestModel? {
            val config = plugin.config
            val prefix = "Quests.$name"

            val rawType = config.getString("$prefix.type")

            val type: QuestType?
            rawType ?: return null
            type = when(rawType.toUpperCase()) {
                "ITEM" -> QuestType.ITEM
                "KILL" -> QuestType.KILL
                else   -> null
            }

            type ?: return null

            val targets = mutableMapOf<String, Int>()
            val targetsSection = config.getConfigurationSection("$prefix.target")!!.getKeys(false)
            for (target in targetsSection) {
                val rewardAmount = config.getInt("$prefix.target.$target")

                targets[target] = rewardAmount
            }

            val rewardItems = mutableMapOf<String, Int>()
            val rewardsSection = config.getConfigurationSection("$prefix.reward")!!.getKeys(false)
            for (rewardType in rewardsSection) {
                val rewardAmount = config.getInt("$prefix.reward.$rewardType")

                rewardItems[rewardType] = rewardAmount
            }

            return QuestModel(name, type, targets, rewardItems)
        }

        fun updateItemDescription(item: ItemStack, quest: QuestModel, newAmount: Int) {
            //TODO: Finish it
        }

        fun getAllQuestNotesFromInventory(): List<ItemStack> {
            //TODO: Finish it

            return listOf()
        }

        fun updateItemQuestNoteNBT(note: ItemStack) {
            //TODO: Finish it
        }
    }
}