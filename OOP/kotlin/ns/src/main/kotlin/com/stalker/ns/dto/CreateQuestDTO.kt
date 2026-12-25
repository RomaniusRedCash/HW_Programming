package com.stalker.ns.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class CreateQuestDTO(
    @field:NotBlank(message = "Название квеста обязательно")
    val name: String = "",

    @field:NotNull(message = "ID квестодателя обязателен")
    val giverNpcId: Int? = null
)
