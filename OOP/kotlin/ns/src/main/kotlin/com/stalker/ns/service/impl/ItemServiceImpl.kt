package com.stalker.ns.service.impl

import com.stalker.ns.entity.Item
import com.stalker.ns.repository.ItemRepository
import com.stalker.ns.service.ItemService
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ItemServiceImpl(
    private val itemRepository: ItemRepository
) : ItemService {
    override fun findAll(): List<Item> = itemRepository.findAll()
    override fun findById(id: Int): Item? = itemRepository.findByIdOrNull(id)
    override fun findByNameContaining(name: String): List<Item> =
    itemRepository.findByNameContainingIgnoreCase(name)
    override fun findByTypeId(typeId: Int): List<Item> = itemRepository.findByTypeId(typeId)

    @Transactional
    override fun save(item: Item): Item = itemRepository.save(item)

    @Transactional
    override fun deleteById(id: Int) = itemRepository.deleteById(id)
}
