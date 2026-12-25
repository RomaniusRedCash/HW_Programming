package com.stalker.ns.repository

import com.stalker.ns.entity.Faction
import com.stalker.ns.entity.Location
import com.stalker.ns.entity.Npc
import com.stalker.ns.entity.Quest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.test.context.TestPropertySource

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = ["spring.jpa.hibernate.ddl-auto=validate"])
class QuestRepositoryTest @Autowired constructor(
    private val questRepository: QuestRepository,
        private val npcRepository: NpcRepository,
            private val factionRepository: FactionRepository,
                private val locationRepository: LocationRepository
) {

    @Test
    fun `findByGiverNpcId should return quests of given npc`() {
        val faction = factionRepository.save(Faction(name = "Тестовая фракция"))
        val location = locationRepository.save(Location(name = "Тестовая локация"))
        val npc = npcRepository.save(Npc(name = "Тестовый NPC", faction = faction, location = location))
        questRepository.save(Quest(name = "Тестовый квест", giverNpc = npc))
        val result = questRepository.findByGiverNpcId(npc.id)
        assertEquals(1, result.size)
        assertEquals("Тестовый квест", result[0].name)
    }
}
