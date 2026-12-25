package com.stalker.ns.controller

import tools.jackson.databind.ObjectMapper
import com.stalker.ns.dto.CreateFactionDTO
import com.stalker.ns.dto.CreateQuestDTO
import com.stalker.ns.entity.Faction
import com.stalker.ns.entity.Location
import com.stalker.ns.entity.Npc
import com.stalker.ns.entity.Quest
import com.stalker.ns.repository.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithAnonymousUser
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.context.WebApplicationContext

@SpringBootTest
@Transactional
@WithMockUser(roles = ["USER"])
class QuestControllerIntegrationTest @Autowired constructor(
    private val context: WebApplicationContext,
    private val objectMapper: ObjectMapper,
    private val questRepository: QuestRepository,
    private val questRewardRepository: QuestRewardRepository,
    private val npcRepository: NpcRepository,
    private val factionRepository: FactionRepository,
    private val locationRepository: LocationRepository
) {

    private lateinit var mockMvc: MockMvc
    private lateinit var faction: Faction
    private lateinit var npc: Npc

    @BeforeEach
    fun setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
            .apply<DefaultMockMvcBuilder>(springSecurity())
            .build()
        questRewardRepository.deleteAllInBatch()
        questRepository.deleteAllInBatch()
        npcRepository.deleteAllInBatch()
        factionRepository.deleteAllInBatch()
        locationRepository.deleteAllInBatch()

        faction = factionRepository.save(Faction(name = "Одиночки"))
        val location = locationRepository.save(Location(name = "Кордон"))
        npc = npcRepository.save(Npc(name = "Шустрый", faction = faction, location = location))
    }

    @Test
    fun `getAllQuests should return empty list`() {
        mockMvc.perform(get("/api/quests"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$").isArray)
            .andExpect(jsonPath("$.length()").value(0))
    }

    @Test
    fun `createQuest should return created quest`() {
        val dto = CreateQuestDTO(name = "Куртка для Шустрого", giverNpcId = npc.id)
        mockMvc.perform(
            post("/api/quests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.name").value("Куртка для Шустрого"))
            .andExpect(jsonPath("$.giverNpcName").value("Шустрый"))
            .andExpect(jsonPath("$.factionName").value("Одиночки"))
    }

    @Test
    fun `getQuestById when exists should return quest`() {
        val quest = questRepository.save(Quest(name = "Куртка для Шустрого", giverNpc = npc))
        mockMvc.perform(get("/api/quests/{id}", quest.id))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(quest.id))
            .andExpect(jsonPath("$.name").value("Куртка для Шустрого"))
    }

    @Test
    fun `getQuestById when not exists should return 404`() {
        mockMvc.perform(get("/api/quests/999999"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `searchQuests should return matching quests`() {
        questRepository.save(Quest(name = "Куртка для Шустрого", giverNpc = npc))
        mockMvc.perform(get("/api/quests/search").param("name", "куртка"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].name").value("Куртка для Шустрого"))
    }

    @Test
    @WithAnonymousUser
    fun `getAllQuests without auth should return 401`() {
        mockMvc.perform(get("/api/quests"))
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `createQuest with blank name should return 400`() {
        val dto = CreateQuestDTO(name = "", giverNpcId = null)
        mockMvc.perform(
            post("/api/quests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.name").exists())
    }

    @Test
    fun `createFaction with duplicate name should return 409`() {
        val dto = CreateFactionDTO(name = faction.name)
        mockMvc.perform(
            post("/api/factions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto))
        )
            .andExpect(status().isConflict)
    }
}
