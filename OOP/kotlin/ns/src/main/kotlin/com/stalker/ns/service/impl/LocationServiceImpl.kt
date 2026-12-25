package com.stalker.ns.service.impl

import com.stalker.ns.entity.Location
import com.stalker.ns.repository.LocationRepository
import com.stalker.ns.service.LocationService
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class LocationServiceImpl(
    private val locationRepository: LocationRepository
) : LocationService {
    override fun findAll(): List<Location> = locationRepository.findAll()
    override fun findById(id: Int): Location? = locationRepository.findByIdOrNull(id)
    override fun findByName(name: String): Location? = locationRepository.findByName(name)

    @Transactional
    override fun save(location: Location): Location = locationRepository.save(location)

    @Transactional
    override fun deleteById(id: Int) = locationRepository.deleteById(id)
}
