package com.stalker.ns.controller

import com.stalker.ns.dto.CreateFactionDTO
import com.stalker.ns.dto.FactionDTO
import com.stalker.ns.entity.Faction
import com.stalker.ns.service.FactionService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/factions")
class FactionController(private val factionService: FactionService) {

    @GetMapping
    fun getAll(): List<FactionDTO> = factionService.findAll().map { FactionDTO(it.id, it.name) }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Int): ResponseEntity<FactionDTO> =
    factionService.findById(id)?.let { ResponseEntity.ok(FactionDTO(it.id, it.name)) }
    ?: ResponseEntity.notFound().build()

    @PostMapping
    fun create(@Valid @RequestBody dto: CreateFactionDTO): ResponseEntity<FactionDTO> {
        val saved = factionService.save(Faction(name = dto.name))
        return ResponseEntity.status(HttpStatus.CREATED).body(FactionDTO(saved.id, saved.name))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Int, @Valid @RequestBody dto: CreateFactionDTO): ResponseEntity<FactionDTO> {
        val faction = factionService.findById(id) ?: return ResponseEntity.notFound().build()
        faction.name = dto.name
        val saved = factionService.save(faction)
        return ResponseEntity.ok(FactionDTO(saved.id, saved.name))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Int): ResponseEntity<Void> {
        if (factionService.findById(id) == null) return ResponseEntity.notFound().build()
            factionService.deleteById(id)
            return ResponseEntity.noContent().build()
    }
}
