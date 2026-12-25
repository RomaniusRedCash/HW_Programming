package com.stalker.ns.repository

import com.stalker.ns.entity.Faction
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface FactionRepository : JpaRepository<Faction, Int> {
    fun findByName(name: String): Faction?
    fun existsByName(name: String): Boolean
}
