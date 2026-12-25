package com.stalker.ns.dto

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive

data class CreateQuestRewardDTO(
    @field:NotNull(message = "ID квеста обязателен")
    val questId: Int? = null,

    @field:NotNull(message = "ID предмета обязателен")
    val itemId: Int? = null,

    @field:Positive(message = "Количество должно быть положительным")
    val num: Int = 1
)
