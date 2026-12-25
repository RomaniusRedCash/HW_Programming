package com.stalker.ns.controller

import com.stalker.ns.dto.CreateItemTypeDTO
import com.stalker.ns.dto.ItemTypeDTO
import com.stalker.ns.entity.ItemType
import com.stalker.ns.service.ItemTypeService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/item_types")
class ItemTypeController(private val itemTypeService: ItemTypeService) {

    @GetMapping
    fun getAll(): List<ItemTypeDTO> =
    itemTypeService.findAll().map { ItemTypeDTO(it.id, it.name) }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Int): ResponseEntity<ItemTypeDTO> =
    itemTypeService.findById(id)?.let { ResponseEntity.ok(ItemTypeDTO(it.id, it.name)) }
    ?: ResponseEntity.notFound().build()

    @PostMapping
    fun create(@Valid @RequestBody dto: CreateItemTypeDTO): ResponseEntity<ItemTypeDTO> {
        val saved = itemTypeService.save(ItemType(name = dto.name))
        return ResponseEntity.status(HttpStatus.CREATED).body(ItemTypeDTO(saved.id, saved.name))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Int, @Valid @RequestBody dto: CreateItemTypeDTO): ResponseEntity<ItemTypeDTO> {
        val itemType = itemTypeService.findById(id) ?: return ResponseEntity.notFound().build()
        itemType.name = dto.name
        val saved = itemTypeService.save(itemType)
        return ResponseEntity.ok(ItemTypeDTO(saved.id, saved.name))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Int): ResponseEntity<Void> {
        if (itemTypeService.findById(id) == null) return ResponseEntity.notFound().build()
            itemTypeService.deleteById(id)
            return ResponseEntity.noContent().build()
    }
}
