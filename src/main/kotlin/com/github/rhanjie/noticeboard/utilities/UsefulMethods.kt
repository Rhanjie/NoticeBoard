package com.github.rhanjie.noticeboard.utilities

import com.github.rhanjie.mines.utilities.database.UpdateQuery
import com.github.rhanjie.noticeboard.NoticeBoard
import com.github.rhanjie.noticeboard.utilities.cache.NoticeBoardModel
import org.bukkit.Bukkit
import org.bukkit.Location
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
            preparedStatement.setInt(3, location.blockZ)

            query.execute()

            val noticeBoards = NoticeBoard.access.noticeBoards
            noticeBoards[location] = NoticeBoardModel()

            return true
        }

        fun isThereNoticeBoard(location: Location): Boolean {
            location.world ?: return false

            val query = databaseManager.selectQuery()
            val preparedStatement = query.setQuery("SELECT * FROM notice_boards " +
                    "WHERE world_uuid = ? AND pos_x = ? AND pos_y = ? AND pos_z = ?")

            preparedStatement ?: return false

            val uuid: String = location.world?.uid.toString()
            preparedStatement.setString(1, uuid)
            preparedStatement.setInt(2, location.blockX)
            preparedStatement.setInt(3, location.blockY)
            preparedStatement.setInt(4, location.blockZ)

            query.execute()

            query.resultSet ?: return false
            val resultSet = query.resultSet as ResultSet

            return resultSet.next()
        }

        fun getAllNoticeBoards(): ResultSet? {
            val query = databaseManager.selectQuery()
            query.setQuery("SELECT * FROM notice_boards;")
            query.execute()

            return query.resultSet;
        }
    }
}