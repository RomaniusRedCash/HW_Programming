package com.stalker.ns.service.impl

import com.stalker.ns.entity.ItemType
import com.stalker.ns.repository.ItemTypeRepository
import com.stalker.ns.service.ItemTypeService
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ItemTypeServiceImpl(
    private val itemTypeRepository: ItemTypeRepository
) : ItemTypeService {
    override fun findAll(): List<ItemType> = itemTypeRepository.findAll()
    override fun findById(id: Int): ItemType? = itemTypeRepository.findByIdOrNull(id)
    override fun findByName(name: String): ItemType? = itemTypeRepository.findByName(name)

    @Transactional
    override fun save(itemType: ItemType): ItemType = itemTypeRepository.save(itemType)

    @Transactional
    override fun deleteById(id: Int) = itemTypeRepository.deleteById(id)
}
