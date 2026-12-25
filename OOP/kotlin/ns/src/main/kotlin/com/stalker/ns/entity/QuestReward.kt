package com.stalker.ns.entity

import jakarta.persistence.*

@Entity
@Table(name = "quest_rewards")
class QuestReward(
    @EmbeddedId
    var id: QuestRewardId = QuestRewardId(),

    @Column(name = "num", nullable = false)
    var num: Int = 1,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("questId")
    @JoinColumn(name = "quest_id", nullable = false)
    var quest: Quest? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("itemId")
    @JoinColumn(name = "item_id", nullable = false)
    var item: Item? = null
)
