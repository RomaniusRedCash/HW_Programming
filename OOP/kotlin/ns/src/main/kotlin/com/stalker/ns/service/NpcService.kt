package com.stalker.ns.service

import com.stalker.ns.entity.Npc
import com.stalker.ns.entity.Faction

interface NpcService {
    fun findAll(): List<Npc>
    fun findById(id: Int): Npc?
    fun findByNameContaining(name: String): List<Npc>
    fun findByFactionId(factionId: Int): List<Npc>
    fun findByLocationId(locationId: Int): List<Npc>
    fun save(npc: Npc): Npc
    fun deleteById(id: Int)
}
