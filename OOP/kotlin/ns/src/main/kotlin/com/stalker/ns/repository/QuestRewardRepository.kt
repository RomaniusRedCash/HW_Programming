package com.stalker.ns.repository

import com.stalker.ns.entity.QuestReward
import com.stalker.ns.entity.QuestRewardId
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface QuestRewardRepository : JpaRepository<QuestReward, QuestRewardId> {
    fun findByIdQuestId(questId: Int): List<QuestReward>
    fun findByIdItemId(itemId: Int): List<QuestReward>
}
