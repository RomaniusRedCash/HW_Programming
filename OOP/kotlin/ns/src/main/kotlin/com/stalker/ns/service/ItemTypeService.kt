package com.stalker.ns.service

import com.stalker.ns.entity.ItemType

interface ItemTypeService {
    fun findAll(): List<ItemType>
    fun findById(id: Int): ItemType?
    fun findByName(name: String): ItemType?
    fun save(itemType: ItemType): ItemType
    fun deleteById(id: Int)
}
