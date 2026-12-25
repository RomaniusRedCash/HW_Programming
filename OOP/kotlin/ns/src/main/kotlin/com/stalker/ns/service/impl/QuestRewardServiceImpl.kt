package com.stalker.ns.service.impl

import com.stalker.ns.entity.QuestReward
import com.stalker.ns.entity.QuestRewardId
import com.stalker.ns.repository.QuestRewardRepository
import com.stalker.ns.service.QuestRewardService
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class QuestRewardServiceImpl(
    private val questRewardRepository: QuestRewardRepository
) : QuestRewardService {
    override fun findById(id: QuestRewardId): QuestReward? =
    questRewardRepository.findByIdOrNull(id)
    override fun findByQuestId(questId: Int): List<QuestReward> =
    questRewardRepository.findByIdQuestId(questId)
    override fun findByItemId(itemId: Int): List<QuestReward> =
    questRewardRepository.findByIdItemId(itemId)

    @Transactional
    override fun save(questReward: QuestReward): QuestReward = questRewardRepository.save(questReward)

    @Transactional
    override fun deleteById(id: QuestRewardId) = questRewardRepository.deleteById(id)
}
