package com.stalker.ns.dto

import jakarta.validation.constraints.NotBlank

data class CreateLocationDTO(
    @field:NotBlank(message = "Название локации обязательно")
    val name: String = ""
)
