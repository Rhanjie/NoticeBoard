package com.github.rhanjie.noticeboard.utilities.cache

enum class QuestType { ITEM, KILL }
class QuestModel constructor(
    val name: String, val type: QuestType,
    val targets: MutableMap<String, Int>,
    val rewards: MutableMap<String, Int>) {

    var playerUuid = ""
    fun addPlayer(uuid: String) {
        playerUuid = uuid
    }
}