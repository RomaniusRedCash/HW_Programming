package com.stalker.ns.controller

import com.stalker.ns.dto.*
import com.stalker.ns.entity.Quest
import com.stalker.ns.entity.QuestReward
import com.stalker.ns.service.NpcService
import com.stalker.ns.service.QuestRewardService
import com.stalker.ns.service.QuestService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/quests")
class QuestController(
    private val questService: QuestService,
        private val npcService: NpcService,
            private val questRewardService: QuestRewardService
) {

    @GetMapping
    fun getAll(): List<QuestDTO> = questService.findAll().map { it.toDTO() }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Int): ResponseEntity<QuestDTO> =
    questService.findById(id)?.let { ResponseEntity.ok(it.toDTO()) }
    ?: ResponseEntity.notFound().build()

    @GetMapping("/search")
    fun search(@RequestParam name: String): List<QuestDTO> =
    questService.findByNameContaining(name).map { it.toDTO() }

    @GetMapping("/by-npc/{npcId}")
    fun byNpc(@PathVariable npcId: Int): List<QuestDTO> =
    questService.findByGiverNpcId(npcId).map { it.toDTO() }

    @GetMapping("/{id}/rewards")
    fun rewards(@PathVariable id: Int): ResponseEntity<List<QuestRewardDTO>> {
        if (questService.findById(id) == null) return ResponseEntity.notFound().build()
            return ResponseEntity.ok(questRewardService.findByQuestId(id).map { it.toRewardDTO() })
    }

    @PostMapping
    fun create(@Valid @RequestBody dto: CreateQuestDTO): ResponseEntity<QuestDTO> {
        val npc = npcService.findById(dto.giverNpcId!!) ?: return ResponseEntity.badRequest().build()
        val saved = questService.save(Quest(name = dto.name, giverNpc = npc))
        return ResponseEntity.status(HttpStatus.CREATED).body(saved.toDTO())
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Int, @Valid @RequestBody dto: CreateQuestDTO): ResponseEntity<QuestDTO> {
        val quest = questService.findById(id) ?: return ResponseEntity.notFound().build()
        val npc = npcService.findById(dto.giverNpcId!!) ?: return ResponseEntity.badRequest().build()
        quest.name = dto.name
        quest.giverNpc = npc
        return ResponseEntity.ok(questService.save(quest).toDTO())
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Int): ResponseEntity<Void> {
        if (questService.findById(id) == null) return ResponseEntity.notFound().build()
            questService.deleteById(id)
            return ResponseEntity.noContent().build()
    }

    private fun Quest.toDTO() = QuestDTO(
        id = id,
        name = name,
        giverNpcId = giverNpc?.id,
        giverNpcName = giverNpc?.name,
        factionName = giverNpc?.faction?.name,
        locationName = giverNpc?.location?.name
    )

    private fun QuestReward.toRewardDTO() = QuestRewardDTO(
        questId = id.questId,
        itemId = id.itemId,
        itemName = item?.name,
        num = num
    )
}
