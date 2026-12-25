package com.stalker.ns.dto

import jakarta.validation.constraints.NotBlank

data class CreateFactionDTO(
    @field:NotBlank(message = "Название фракции обязательно")
    val name: String = ""
)
