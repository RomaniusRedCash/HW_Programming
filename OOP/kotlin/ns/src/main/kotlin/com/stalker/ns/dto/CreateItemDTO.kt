package com.stalker.ns.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class CreateItemDTO(
    @field:NotBlank(message = "Название предмета обязательно")
    val name: String = "",

    @field:NotNull(message = "ID типа обязателен")
    val typeId: Int? = null
)
