package com.stalker.ns.dto

data class QuestDTO(
    val id: Int,
    val name: String,
    val giverNpcId: Int?,
    val giverNpcName: String?,
    val factionName: String?,
    val locationName: String?
)
