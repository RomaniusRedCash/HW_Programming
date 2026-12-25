package com.stalker.ns.entity

import jakarta.persistence.*

@Entity
@Table(name = "npcs")
class Npc(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int = 0,

    @Column(nullable = false, unique = true)
    var name: String = "",

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "faction_id", nullable = false)
    var faction: Faction? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    var location: Location? = null,

    @OneToMany(mappedBy = "giverNpc", fetch = FetchType.LAZY)
    var quests: MutableSet<Quest> = mutableSetOf()
)
