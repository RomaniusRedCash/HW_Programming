package com.stalker.ns.service.impl

import com.stalker.ns.entity.Faction
import com.stalker.ns.repository.FactionRepository
import com.stalker.ns.service.FactionService
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class FactionServiceImpl(
    private val factionRepository: FactionRepository
) : FactionService {
    override fun findAll(): List<Faction> = factionRepository.findAll()
    override fun findById(id: Int): Faction? = factionRepository.findByIdOrNull(id)
    override fun findByName(name: String): Faction? = factionRepository.findByName(name)

    @Transactional
    override fun save(faction: Faction): Faction = factionRepository.save(faction)

    @Transactional
    override fun deleteById(id: Int) = factionRepository.deleteById(id)
}
