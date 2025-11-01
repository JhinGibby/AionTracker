package sv.aiontracker.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import sv.aiontracker.model.*;
import sv.aiontracker.model.db.*;
import sv.aiontracker.repository.db.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class EtlServiceImpl implements EtlService {

    private final DimDateRepository dimDateRepository;
    private final DimPlayerRepository dimPlayerRepository;
    private final DimSkillRepository dimSkillRepository;
    private final DimItemRepository dimItemRepository;
    private final FactEventRepository factEventRepository;
    private final TransactionTemplate transactionTemplate;

    @Value("${aiontracker.character.name:You}")
    private String characterName;

    @Override
    public void processAndLoad(LogParseResult parseResult) {
        transactionTemplate.execute(status -> {
            long startTime = System.currentTimeMillis();

            Map<LocalDate, DimDate> dateCache = new HashMap<>();
            Map<String, DimPlayer> playerCache = new HashMap<>();
            Map<String, DimSkill> skillCache = new HashMap<>();
            Map<Integer, DimItem> itemCache = new HashMap<>();

            List<FactEvent> factEvents = new ArrayList<>();

            for (DamageEvent event : parseResult.getDamageEvents()) {
                FactEvent fact = new FactEvent();
                fact.setTimestamp(event.getTimestamp());
                fact.setDimDate(getOrCreateDate(event.getTimestamp().toLocalDate(), dateCache));
                fact.setSourcePlayer(getOrCreatePlayer(event.getSourceName(), playerCache));
                fact.setTargetPlayer(getOrCreatePlayer(event.getTargetName(), playerCache));
                fact.setDimSkill(getOrCreateSkill(event.getSkillName(), skillCache));
                fact.setDamageAmount(event.getDamageAmount());
                fact.setCritical(event.isCritical());
                factEvents.add(fact);
            }

            for (HealingEvent event : parseResult.getHealingEvents()) {
                FactEvent fact = new FactEvent();
                fact.setTimestamp(event.getTimestamp());
                fact.setDimDate(getOrCreateDate(event.getTimestamp().toLocalDate(), dateCache));
                fact.setSourcePlayer(getOrCreatePlayer(event.getSourceName(), playerCache));
                fact.setTargetPlayer(getOrCreatePlayer(event.getTargetName(), playerCache));
                fact.setDimSkill(getOrCreateSkill(event.getSkillName(), skillCache));
                fact.setHealingAmount(event.getAmount());
                fact.setCritical(event.isCritical());
                factEvents.add(fact);
            }

            for (DefenseEvent event : parseResult.getDefenseEvents()) {
                FactEvent fact = new FactEvent();
                fact.setTimestamp(event.getTimestamp());
                fact.setDimDate(getOrCreateDate(event.getTimestamp().toLocalDate(), dateCache));
                fact.setSourcePlayer(getOrCreatePlayer(event.getSourceName(), playerCache));
                fact.setTargetPlayer(getOrCreatePlayer(event.getTargetName(), playerCache));
                fact.setDefenseType(event.getDefenseType());
                factEvents.add(fact);
            }

            for (LootEvent event : parseResult.getLootEvents()) {
                FactEvent fact = new FactEvent();
                fact.setTimestamp(event.getTimestamp());
                fact.setDimDate(getOrCreateDate(event.getTimestamp().toLocalDate(), dateCache));
                fact.setTargetPlayer(getOrCreatePlayer(event.getReceiverName(), playerCache));

                Integer gameItemId = event.getItemId();
                if (gameItemId == null && event.getItemName() != null) {
                    try {
                        String idStr = event.getItemName().replaceAll("[^\\d]", "");
                        gameItemId = idStr.isEmpty() ? null : Integer.parseInt(idStr);
                    } catch (NumberFormatException ignored) {
                    }
                }

                if (gameItemId == null) {
                    log.warn("Missing game item ID for loot event at {}", event.getTimestamp());
                    continue;
                }

                fact.setDimItem(getOrCreateItem(gameItemId, itemCache));

                fact.setLootQuantity(event.getQuantity());
                factEvents.add(fact);
            }

            for (ResourceEvent event : parseResult.getResourceEvents()) {
                if (event.getResourceType() == ResourceEvent.ResourceType.KINAH) {
                    FactEvent fact = new FactEvent();
                    fact.setTimestamp(event.getTimestamp());
                    fact.setDimDate(getOrCreateDate(event.getTimestamp().toLocalDate(), dateCache));
                    fact.setTargetPlayer(getOrCreatePlayer(characterName, playerCache));
                    fact.setKinahAmount(event.getAmount());
                    factEvents.add(fact);
                }
            }

            if (!factEvents.isEmpty()) {
                factEventRepository.saveAll(factEvents);
            }

            long duration = System.currentTimeMillis() - startTime;
            log.info("ETL process completed in {} ms. Persisted {} new fact events.", duration, factEvents.size());
            return null;
        });
    }

    private DimDate getOrCreateDate(LocalDate fullDate, Map<LocalDate, DimDate> cache) {
        return cache.computeIfAbsent(fullDate, key ->
                dimDateRepository.findByFullDate(key).orElseGet(() -> dimDateRepository.save(new DimDate(key)))
        );
    }

    private DimPlayer getOrCreatePlayer(String name, Map<String, DimPlayer> cache) {
        if (name == null || name.isBlank()) return null;
        return cache.computeIfAbsent(name, key ->
                dimPlayerRepository.findByPlayerName(key).orElseGet(() -> dimPlayerRepository.save(new DimPlayer(key)))
        );
    }

    private DimSkill getOrCreateSkill(String name, Map<String, DimSkill> cache) {
        if (name == null || name.isBlank()) return null;
        return cache.computeIfAbsent(name, key ->
                dimSkillRepository.findBySkillName(key).orElseGet(() -> dimSkillRepository.save(new DimSkill(key)))
        );
    }

    private DimItem getOrCreateItem(Integer gameId, Map<Integer, DimItem> cache) {
        if (gameId == null) return null;
        return cache.computeIfAbsent(gameId, key ->
                dimItemRepository.findByGameItemId(key).orElseGet(() -> dimItemRepository.save(new DimItem(key)))
        );
    }
}