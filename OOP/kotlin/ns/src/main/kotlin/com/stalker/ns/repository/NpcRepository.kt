package com.stalker.ns.repository

import com.stalker.ns.entity.Npc
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface NpcRepository : JpaRepository<Npc, Int> {
    fun findByNameContainingIgnoreCase(name: String): List<Npc>
    fun findByFactionId(factionId: Int): List<Npc>
    fun findByLocationId(locationId: Int): List<Npc>

    @Query("SELECT DISTINCT n FROM Npc n JOIN n.quests q")
    fun findNpcsWithQuests(): List<Npc>

    @Query("SELECT COUNT(q) FROM Quest q WHERE q.giverNpc.id = :npcId")
    fun countQuestsByNpcId(@Param("npcId") npcId: Int): Long
}
