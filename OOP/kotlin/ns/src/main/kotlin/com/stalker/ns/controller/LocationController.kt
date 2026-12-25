package com.stalker.ns.controller

import com.stalker.ns.dto.CreateItemTypeDTO
import com.stalker.ns.dto.LocationDTO
import com.stalker.ns.entity.Location
import com.stalker.ns.service.LocationService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/locations")
class LocationController(private val locationService: LocationService) {

    @GetMapping
    fun getAll(): List<LocationDTO> = locationService.findAll().map { LocationDTO(it.id, it.name) }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Int): ResponseEntity<LocationDTO> =
    locationService.findById(id)?.let { ResponseEntity.ok(LocationDTO(it.id, it.name)) }
    ?: ResponseEntity.notFound().build()

    @PostMapping
    fun create(@Valid @RequestBody dto: CreateItemTypeDTO): ResponseEntity<LocationDTO> {
        val saved = locationService.save(Location(name = dto.name))
        return ResponseEntity.status(HttpStatus.CREATED).body(LocationDTO(saved.id, saved.name))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Int, @Valid @RequestBody dto: CreateItemTypeDTO): ResponseEntity<LocationDTO> {
        val faction = locationService.findById(id) ?: return ResponseEntity.notFound().build()
        faction.name = dto.name
        val saved = locationService.save(faction)
        return ResponseEntity.ok(LocationDTO(saved.id, saved.name))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Int): ResponseEntity<Void> {
        if (locationService.findById(id) == null) return ResponseEntity.notFound().build()
            locationService.deleteById(id)
            return ResponseEntity.noContent().build()
    }
}
