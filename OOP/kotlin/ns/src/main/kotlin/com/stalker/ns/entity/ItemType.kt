package com.stalker.ns.entity

import jakarta.persistence.*

@Entity
@Table(name = "items_type")
class ItemType(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int = 0,

    @Column(nullable = false, unique = true)
    var name: String = "",

    @OneToMany(mappedBy = "type", fetch = FetchType.LAZY)
    var items: MutableSet<Item> = mutableSetOf()
)
