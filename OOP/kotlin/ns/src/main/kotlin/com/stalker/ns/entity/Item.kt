package com.stalker.ns.entity

import jakarta.persistence.*

@Entity
@Table(name = "items")
class Item(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int = 0,

    @Column(nullable = false, unique = true)
    var name: String = "",

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "type_id", nullable = false)
    var type: ItemType? = null,

    @OneToMany(mappedBy = "item", fetch = FetchType.LAZY)
    var questRewards: MutableSet<QuestReward> = mutableSetOf()
)
