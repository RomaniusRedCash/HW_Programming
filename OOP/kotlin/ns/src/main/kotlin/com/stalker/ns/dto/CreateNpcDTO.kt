package com.stalker.ns.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class CreateNpcDTO(
    @field:NotBlank(message = "Имя NPC обязательно")
    val name: String = "",

    @field:NotNull(message = "ID фракции обязателен")
    val factionId: Int? = null,

    @field:NotNull(message = "ID локации обязателен")
    val locationId: Int? = null
)
