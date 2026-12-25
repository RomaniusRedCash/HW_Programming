package com.stalker.ns.repository

import com.stalker.ns.entity.Location
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface LocationRepository : JpaRepository<Location, Int> {
    fun findByName(name: String): Location?
    fun findByNameContainingIgnoreCase(name: String): List<Location>
    fun existsByName(name: String): Boolean
}
