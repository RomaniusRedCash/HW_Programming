package com.stalker.ns.service

import com.stalker.ns.entity.QuestReward
import com.stalker.ns.entity.QuestRewardId
import com.stalker.ns.entity.Item

interface QuestRewardService {
    fun findById(id: QuestRewardId): QuestReward?
    fun findByQuestId(questId: Int): List<QuestReward>
    fun findByItemId(itemId: Int): List<QuestReward>
    fun save(questReward: QuestReward): QuestReward
    fun deleteById(id: QuestRewardId)
}
