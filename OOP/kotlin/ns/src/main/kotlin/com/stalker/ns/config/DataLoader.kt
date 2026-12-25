package com.stalker.ns.config

import com.stalker.ns.entity.*
import com.stalker.ns.repository.*
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import org.springframework.security.crypto.password.PasswordEncoder

@Component
class DataLoader(
    private val factionRepository: FactionRepository,
        private val locationRepository: LocationRepository,
            private val npcRepository: NpcRepository,
                private val questRepository: QuestRepository,
                    private val itemTypeRepository: ItemTypeRepository,
                        private val itemRepository: ItemRepository,
                            private val questRewardRepository: QuestRewardRepository,
                                private val userRepository: UserRepository,
                                    private val passwordEncoder: PasswordEncoder
) : CommandLineRunner {

    override fun run(vararg args: String) {
        if (factionRepository.count() > 0) {
            println("Данные уже есть в БД — загрузка пропущена")
            return
        }
        val loners = factionRepository.save(Faction(name = "Одиночки"))
        val bandits = factionRepository.save(Faction(name = "Бандиты"))
        val traders = factionRepository.save(Faction(name = "Торговцы"))

        val cordon = locationRepository.save(Location(name = "Кордон"))
        val swamps = locationRepository.save(Location(name = "Болота"))
        val bar = locationRepository.save(Location(name = "Бар"))

        val shustry = npcRepository.save(Npc(name = "Шустрый", faction = loners, location = cordon))
        val volk = npcRepository.save(Npc(name = "Волк", faction = loners, location = cordon))
        val akim = npcRepository.save(Npc(name = "Аким", faction = traders, location = cordon))
        val bes = npcRepository.save(Npc(name = "Бес", faction = loners, location = swamps))

        val artifactType = itemTypeRepository.save(ItemType(name = "Артефакт"))
        val weaponType = itemTypeRepository.save(ItemType(name = "Оружие"))
        val moneyType = itemTypeRepository.save(ItemType(name = "Деньги"))
        val ammoType = itemTypeRepository.save(ItemType(name = "Патроны"))
        val recipeType = itemTypeRepository.save(ItemType(name = "Рецепт"))

        val stoneFlower = itemRepository.save(Item(name = "Каменный цветок", type = artifactType))
        val aks74u = itemRepository.save(Item(name = "АКС-74У", type = weaponType))
        val rubles = itemRepository.save(Item(name = "Рубли", type = moneyType))
        val hydraShock = itemRepository.save(Item(name = ".45ACP Hydra-Shock", type = ammoType))
        val krissVector = itemRepository.save(Item(name = "Облегчённый Kriss Super V", type = weaponType))
        val funnelSlime = itemRepository.save(Item(name = "Слизь из Воронки", type = recipeType))

        val jacketQuest = questRepository.save(Quest(name = "Куртка для Шустрого", giverNpc = shustry))
        val documentsQuest = questRepository.save(Quest(name = "Найти документы", giverNpc = volk))
        val undeadQuest = questRepository.save(Quest(name = "Ходячие мертвецы", giverNpc = akim))
        val beerQuest = questRepository.save(Quest(name = "Достать пиво Бесу", giverNpc = bes))

        questRewardRepository.save(QuestReward(num = 2, quest = jacketQuest, item = stoneFlower))
        questRewardRepository.save(QuestReward(num = 1, quest = documentsQuest, item = aks74u))
        questRewardRepository.save(QuestReward(num = 2000, quest = undeadQuest, item = rubles))
        questRewardRepository.save(QuestReward(num = 60, quest = undeadQuest, item = hydraShock))
        questRewardRepository.save(QuestReward(num = 1, quest = undeadQuest, item = krissVector))
        questRewardRepository.save(QuestReward(num = 1, quest = beerQuest, item = funnelSlime))

        userRepository.save(
            User(
                email = "admin@stalker.com",
                 password = passwordEncoder.encode("password123")!!,
                 firstName = "Администратор",
                 lastName = "Системы"
            )
        )

        println("Тестовые данные загружены успешно!")
    }
}
