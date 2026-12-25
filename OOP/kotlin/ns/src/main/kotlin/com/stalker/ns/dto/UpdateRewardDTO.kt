package com.stalker.ns.dto

import jakarta.validation.constraints.Positive

data class UpdateRewardDTO(
    @field:Positive(message = "Количество должно быть положительным")
    val num: Int = 1
)
