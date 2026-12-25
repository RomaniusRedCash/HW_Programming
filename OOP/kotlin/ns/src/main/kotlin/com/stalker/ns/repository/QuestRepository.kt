package com.stalker.ns.repository

import com.stalker.ns.entity.Quest
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface QuestRepository : JpaRepository<Quest, Int> {
    fun findByNameContainingIgnoreCase(name: String): List<Quest>
    fun findByGiverNpcId(giverNpcId: Int): List<Quest>
    fun findByGiverNpcFactionId(factionId: Int): List<Quest>
    fun existsByName(name: String): Boolean

    @Query("SELECT DISTINCT q FROM Quest q JOIN q.rewards r WHERE r.item.id = :itemId")
    fun findByRewardItemId(@Param("itemId") itemId: Int): List<Quest>
}
