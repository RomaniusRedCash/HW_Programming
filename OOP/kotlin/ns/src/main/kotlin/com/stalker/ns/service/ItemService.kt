package com.stalker.ns.service

import com.stalker.ns.entity.Item
import com.stalker.ns.entity.ItemType

interface ItemService {
    fun findAll(): List<Item>
    fun findById(id: Int): Item?
    fun findByNameContaining(name: String): List<Item>
    fun findByTypeId(typeId: Int): List<Item>
    fun save(item: Item): Item
    fun deleteById(id: Int)
}
