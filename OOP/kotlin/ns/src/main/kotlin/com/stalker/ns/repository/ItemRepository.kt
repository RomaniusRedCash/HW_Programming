package com.stalker.ns.repository

import com.stalker.ns.entity.Item
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface ItemRepository : JpaRepository<Item, Int> {
    fun findByNameContainingIgnoreCase(name: String): List<Item>
    fun findByTypeId(typeId: Int): List<Item>

    @Query("SELECT DISTINCT i FROM Item i JOIN i.questRewards qr")
    fun findItemsUsedAsRewards(): List<Item>
}
