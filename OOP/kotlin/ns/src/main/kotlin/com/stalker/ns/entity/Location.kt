package com.stalker.ns.entity

import jakarta.persistence.*

@Entity
@Table(name = "locations")
class Location(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int = 0,

    @Column(nullable = false, unique = true)
    var name: String = "",

    @OneToMany(mappedBy = "location", fetch = FetchType.LAZY)
    var npcs: MutableSet<Npc> = mutableSetOf()
)
