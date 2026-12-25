package com.stalker.ns.controller

import com.stalker.ns.dto.CreateQuestRewardDTO
import com.stalker.ns.dto.QuestRewardDTO
import com.stalker.ns.dto.UpdateRewardDTO
import com.stalker.ns.entity.QuestReward
import com.stalker.ns.entity.QuestRewardId
import com.stalker.ns.service.ItemService
import com.stalker.ns.service.QuestRewardService
import com.stalker.ns.service.QuestService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/rewards")
class QuestRewardController(
    private val questRewardService: QuestRewardService,
        private val questService: QuestService,
            private val itemService: ItemService
) {

    @GetMapping("/{questId}/{itemId}")
    fun get(@PathVariable questId: Int, @PathVariable itemId: Int): ResponseEntity<QuestRewardDTO> =
    questRewardService.findById(QuestRewardId(questId, itemId))
    ?.let { ResponseEntity.ok(it.toDTO()) }
    ?: ResponseEntity.notFound().build()

    @PostMapping
    fun create(@Valid @RequestBody dto: CreateQuestRewardDTO): ResponseEntity<QuestRewardDTO> {
        val quest = questService.findById(dto.questId!!) ?: return ResponseEntity.badRequest().build()
        val item = itemService.findById(dto.itemId!!) ?: return ResponseEntity.badRequest().build()
        val saved = questRewardService.save(QuestReward(num = dto.num, quest = quest, item = item))
        return ResponseEntity.status(HttpStatus.CREATED).body(saved.toDTO())
    }

    @PutMapping("/{questId}/{itemId}")
    fun update(
        @PathVariable questId: Int,
        @PathVariable itemId: Int,
        @Valid @RequestBody dto: UpdateRewardDTO
    ): ResponseEntity<QuestRewardDTO> {
        val reward = questRewardService.findById(QuestRewardId(questId, itemId))
        ?: return ResponseEntity.notFound().build()
        reward.num = dto.num
        return ResponseEntity.ok(questRewardService.save(reward).toDTO())
    }

    @DeleteMapping("/{questId}/{itemId}")
    fun delete(@PathVariable questId: Int, @PathVariable itemId: Int): ResponseEntity<Void> {
        val id = QuestRewardId(questId, itemId)
        if (questRewardService.findById(id) == null) return ResponseEntity.notFound().build()
            questRewardService.deleteById(id)
            return ResponseEntity.noContent().build()
    }

    private fun QuestReward.toDTO() = QuestRewardDTO(
        questId = id.questId, itemId = id.itemId, itemName = item?.name, num = num
    )
}
