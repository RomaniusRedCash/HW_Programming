package com.stalker.ns.service

import com.stalker.ns.entity.Quest
import com.stalker.ns.entity.Npc

interface QuestService {
    fun findAll(): List<Quest>
    fun findById(id: Int): Quest?
    fun findByNameContaining(name: String): List<Quest>
    fun findByGiverNpcId(npcId: Int): List<Quest>
    fun save(quest: Quest): Quest
    fun deleteById(id: Int)
}
