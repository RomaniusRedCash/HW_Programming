package com.stalker.ns.controller

import com.stalker.ns.dto.*
import com.stalker.ns.entity.Item
import com.stalker.ns.service.ItemService
import com.stalker.ns.service.ItemTypeService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/items")
class ItemController(
    private val itemService: ItemService,
        private val itemTypeService: ItemTypeService
) {

    @GetMapping
    fun getAll(): List<ItemDTO> = itemService.findAll().map { it.toDTO() }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Int): ResponseEntity<ItemDTO> =
    itemService.findById(id)?.let { ResponseEntity.ok(it.toDTO()) }
    ?: ResponseEntity.notFound().build()

    @GetMapping("/search")
    fun search(@RequestParam name: String): List<ItemDTO> =
    itemService.findByNameContaining(name).map { it.toDTO() }

    @GetMapping("/by-type/{typeId}")
    fun byType(@PathVariable typeId: Int): List<ItemDTO> =
    itemService.findByTypeId(typeId).map { it.toDTO() }

    @PostMapping
    fun create(@Valid @RequestBody dto: CreateItemDTO): ResponseEntity<ItemDTO> {
        val type = itemTypeService.findById(dto.typeId!!) ?: return ResponseEntity.badRequest().build()
        val saved = itemService.save(Item(name = dto.name, type = type))
        return ResponseEntity.status(HttpStatus.CREATED).body(saved.toDTO())
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Int, @Valid @RequestBody dto: CreateItemDTO): ResponseEntity<ItemDTO> {
        val item = itemService.findById(id) ?: return ResponseEntity.notFound().build()
        val type = itemTypeService.findById(dto.typeId!!) ?: return ResponseEntity.badRequest().build()
        item.name = dto.name
        item.type = type
        return ResponseEntity.ok(itemService.save(item).toDTO())
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Int): ResponseEntity<Void> {
        if (itemService.findById(id) == null) return ResponseEntity.notFound().build()
            itemService.deleteById(id)
            return ResponseEntity.noContent().build()
    }

    private fun Item.toDTO() = ItemDTO(id = id, name = name, typeId = type?.id, typeName = type?.name)
}
