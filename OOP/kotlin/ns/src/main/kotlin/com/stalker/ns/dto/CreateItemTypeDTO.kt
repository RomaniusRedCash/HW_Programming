package com.stalker.ns.dto

import jakarta.validation.constraints.NotBlank

data class CreateItemTypeDTO(
    @field:NotBlank(message = "Название типа обязательно")
    val name: String = ""
)
