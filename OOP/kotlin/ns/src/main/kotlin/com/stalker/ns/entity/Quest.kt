package com.stalker.ns.entity

import jakarta.persistence.*

@Entity
@Table(name = "quests")
class Quest(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int = 0,

    @Column(nullable = false, unique = true)
    var name: String = "",

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "giver_npc_id", nullable = false)
    var giverNpc: Npc? = null,

    @OneToMany(
        mappedBy = "quest",
        fetch = FetchType.LAZY,
        cascade = [CascadeType.ALL],
        orphanRemoval = true
    )
    var rewards: MutableSet<QuestReward> = mutableSetOf()
)
