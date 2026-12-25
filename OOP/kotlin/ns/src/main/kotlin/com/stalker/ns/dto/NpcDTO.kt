package com.stalker.ns.dto

data class NpcDTO(
    val id: Int,
    val name: String,
    val factionId: Int?,
    val factionName: String?,
    val locationId: Int?,
    val locationName: String?
)
