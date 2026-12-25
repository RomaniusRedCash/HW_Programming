package com.stalker.ns.service.impl

import com.stalker.ns.entity.Npc
import com.stalker.ns.repository.NpcRepository
import com.stalker.ns.service.NpcService
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class NpcServiceImpl(
    private val npcRepository: NpcRepository
) : NpcService {
    override fun findAll(): List<Npc> = npcRepository.findAll()
    override fun findById(id: Int): Npc? = npcRepository.findByIdOrNull(id)
    override fun findByNameContaining(name: String): List<Npc> =
    npcRepository.findByNameContainingIgnoreCase(name)
    override fun findByFactionId(factionId: Int): List<Npc> = npcRepository.findByFactionId(factionId)
    override fun findByLocationId(locationId: Int): List<Npc> = npcRepository.findByLocationId(locationId)

    @Transactional
    override fun save(npc: Npc): Npc = npcRepository.save(npc)

    @Transactional
    override fun deleteById(id: Int) = npcRepository.deleteById(id)
}
