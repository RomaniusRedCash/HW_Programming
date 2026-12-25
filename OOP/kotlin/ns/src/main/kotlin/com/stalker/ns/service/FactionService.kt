package com.stalker.ns.service

import com.stalker.ns.entity.Faction

interface FactionService {
    fun findAll(): List<Faction>
    fun findById(id: Int): Faction?
    fun findByName(name: String): Faction?
    fun save(faction: Faction): Faction
    fun deleteById(id: Int)
}
