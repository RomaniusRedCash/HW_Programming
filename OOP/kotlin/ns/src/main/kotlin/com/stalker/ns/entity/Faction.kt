package com.stalker.ns.entity

import jakarta.persistence.*

@Entity
@Table(name = "factions")
class Faction(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int = 0,

    @Column(nullable = false, unique = true)
    var name: String = "",

    @OneToMany(mappedBy = "faction", fetch = FetchType.LAZY)
    var npcs: MutableSet<Npc> = mutableSetOf()
)
