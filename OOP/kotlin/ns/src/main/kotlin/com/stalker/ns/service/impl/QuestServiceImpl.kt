package com.stalker.ns.service.impl

import com.stalker.ns.entity.Quest
import com.stalker.ns.repository.QuestRepository
import com.stalker.ns.service.QuestService
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class QuestServiceImpl(
    private val questRepository: QuestRepository
) : QuestService {
    override fun findAll(): List<Quest> = questRepository.findAll()
    override fun findById(id: Int): Quest? = questRepository.findByIdOrNull(id)
    override fun findByNameContaining(name: String): List<Quest> =
    questRepository.findByNameContainingIgnoreCase(name)
    override fun findByGiverNpcId(npcId: Int): List<Quest> = questRepository.findByGiverNpcId(npcId)

    @Transactional
    override fun save(quest: Quest): Quest = questRepository.save(quest)

    @Transactional
    override fun deleteById(id: Int) = questRepository.deleteById(id)
}
