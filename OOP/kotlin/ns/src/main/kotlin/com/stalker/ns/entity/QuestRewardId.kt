package com.stalker.ns.entity

import jakarta.persistence.Embeddable
import java.io.Serializable

@Embeddable
data class QuestRewardId(
    var questId: Int = 0,
    var itemId: Int = 0
) : Serializable
