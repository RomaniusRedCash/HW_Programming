package com.stalker.ns.service

import com.stalker.ns.entity.Location

interface LocationService {
    fun findAll(): List<Location>
    fun findById(id: Int): Location?
    fun findByName(name: String): Location?
    fun save(location: Location): Location
    fun deleteById(id: Int)
}
