package com.stalker.ns.repository

import com.stalker.ns.entity.ItemType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ItemTypeRepository : JpaRepository<ItemType, Int> {
    fun findByName(name: String): ItemType?
    fun existsByName(name: String): Boolean
}
