package com.stalker.ns.controller

import com.stalker.ns.dto.*
import com.stalker.ns.entity.Npc
import com.stalker.ns.service.FactionService
import com.stalker.ns.service.LocationService
import com.stalker.ns.service.NpcService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/npcs")
class NpcController(
    private val npcService: NpcService,
        private val factionService: FactionService,
            private val locationService: LocationService
) {

    @GetMapping
    fun getAll(): List<NpcDTO> = npcService.findAll().map { it.toDTO() }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Int): ResponseEntity<NpcDTO> =
    npcService.findById(id)?.let { ResponseEntity.ok(it.toDTO()) }
    ?: ResponseEntity.notFound().build()

    @GetMapping("/search")
    fun search(@RequestParam name: String): List<NpcDTO> =
    npcService.findByNameContaining(name).map { it.toDTO() }

    @GetMapping("/by-faction/{factionId}")
    fun byFaction(@PathVariable factionId: Int): List<NpcDTO> =
    npcService.findByFactionId(factionId).map { it.toDTO() }

    @GetMapping("/by-location/{locationId}")
    fun byLocation(@PathVariable locationId: Int): List<NpcDTO> =
    npcService.findByLocationId(locationId).map { it.toDTO() }

    @PostMapping
    fun create(@Valid @RequestBody dto: CreateNpcDTO): ResponseEntity<NpcDTO> {
        val faction = factionService.findById(dto.factionId!!) ?: return ResponseEntity.badRequest().build()
        val location = locationService.findById(dto.locationId!!) ?: return ResponseEntity.badRequest().build()
        val saved = npcService.save(Npc(name = dto.name, faction = faction, location = location))
        return ResponseEntity.status(HttpStatus.CREATED).body(saved.toDTO())
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Int, @Valid @RequestBody dto: CreateNpcDTO): ResponseEntity<NpcDTO> {
        val npc = npcService.findById(id) ?: return ResponseEntity.notFound().build()
        val faction = factionService.findById(dto.factionId!!) ?: return ResponseEntity.badRequest().build()
        val location = locationService.findById(dto.locationId!!) ?: return ResponseEntity.badRequest().build()
        npc.name = dto.name
        npc.faction = faction
        npc.location = location
        return ResponseEntity.ok(npcService.save(npc).toDTO())
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Int): ResponseEntity<Void> {
        if (npcService.findById(id) == null) return ResponseEntity.notFound().build()
            npcService.deleteById(id)
            return ResponseEntity.noContent().build()
    }

    private fun Npc.toDTO() = NpcDTO(
        id = id, name = name,
        factionId = faction?.id, factionName = faction?.name,
        locationId = location?.id, locationName = location?.name
    )
}
