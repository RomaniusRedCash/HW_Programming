package com.stalker.ns.service

import com.stalker.ns.entity.Faction
import com.stalker.ns.entity.Location
import com.stalker.ns.entity.Npc
import com.stalker.ns.entity.Quest
import com.stalker.ns.repository.QuestRepository
import com.stalker.ns.service.impl.QuestServiceImpl
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class QuestServiceTest {

    @Mock
    lateinit var questRepository: QuestRepository

    @InjectMocks
    lateinit var questService: QuestServiceImpl

    private lateinit var testQuest: Quest

    @BeforeEach
    fun setUp() {
        val faction = Faction(id = 1, name = "Одиночки")
        val location = Location(id = 1, name = "Кордон")
        val npc = Npc(id = 1, name = "Шустрый", faction = faction, location = location)
        testQuest = Quest(id = 1, name = "Куртка для Шустрого", giverNpc = npc)
    }

    @Test
    fun `findAll should return all quests`() {
        whenever(questRepository.findAll()).thenReturn(listOf(testQuest))
        val result = questService.findAll()
        assertEquals(1, result.size)
        assertEquals("Куртка для Шустрого", result[0].name)
        verify(questRepository).findAll()
    }

    @Test
    fun `findById when quest exists should return quest`() {
        whenever(questRepository.findById(1)).thenReturn(Optional.of(testQuest))
        val result = questService.findById(1)
        assertNotNull(result)
        assertEquals("Куртка для Шустрого", result!!.name)
        verify(questRepository).findById(1)
    }

    @Test
    fun `findById when quest not exists should return null`() {
        whenever(questRepository.findById(999)).thenReturn(Optional.empty())
        val result = questService.findById(999)
        assertNull(result)
        verify(questRepository).findById(999)
    }

    @Test
    fun `save should return saved quest`() {
        whenever(questRepository.save(any<Quest>())).thenReturn(testQuest)
        val result = questService.save(testQuest)
        assertEquals("Куртка для Шустрого", result.name)
        verify(questRepository).save(testQuest)
    }

    @Test
    fun `deleteById should call repository`() {
        questService.deleteById(1)
        verify(questRepository).deleteById(1)
    }

    @Test
    fun `findByNameContaining should use ignore case search`() {
        whenever(questRepository.findByNameContainingIgnoreCase("куртка")).thenReturn(listOf(testQuest))
        val result = questService.findByNameContaining("куртка")
        assertEquals(1, result.size)
        verify(questRepository).findByNameContainingIgnoreCase("куртка")
    }

    @Test
    fun `findByGiverNpcId should return quests of npc`() {
        whenever(questRepository.findByGiverNpcId(1)).thenReturn(listOf(testQuest))
        val result = questService.findByGiverNpcId(1)
        assertEquals(1, result.size)
        verify(questRepository).findByGiverNpcId(1)
    }
}
