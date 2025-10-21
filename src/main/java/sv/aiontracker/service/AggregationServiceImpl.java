package sv.aiontracker.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import sv.aiontracker.model.db.FactEvent;
import sv.aiontracker.model.db.SummaryCombatStats;
import sv.aiontracker.repository.db.FactEventRepository;
import sv.aiontracker.repository.db.SummaryCombatStatsRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class AggregationServiceImpl implements AggregationService {

    private final FactEventRepository factEventRepository;
    private final SummaryCombatStatsRepository summaryCombatStatsRepository;
    private final TransactionTemplate transactionTemplate;

    private long lastProcessedEventId = 0L;

    @Override
    @Scheduled(fixedDelay = 300000) // Run every 5 minutes
    public void performAggregation() {
        // Using TransactionTemplate for programmatic transaction management to avoid AOP proxying issues.
        transactionTemplate.execute(status -> {
            log.info("Starting background aggregation process for events after ID: {}", lastProcessedEventId);
            long startTime = System.currentTimeMillis();

            List<FactEvent> newEvents = factEventRepository.findAllByEventIdGreaterThan(lastProcessedEventId);

            if (newEvents.isEmpty()) {
                log.info("No new events to aggregate.");
                return null;
            }

            Map<String, SummaryCombatStats> summaryCache = new HashMap<>();

            for (FactEvent event : newEvents) {
                if (event.getDamageAmount() > 0 && event.getDimSkill() != null && event.getSourcePlayer() != null && event.getTargetPlayer() != null && event.getDimDate() != null) {
                    String cacheKey = String.format("%d-%d-%d-%d",
                            event.getDimDate().getDateSk(),
                            event.getSourcePlayer().getPlayerSk(),
                            event.getTargetPlayer().getPlayerSk(),
                            event.getDimSkill().getSkillSk());

                    SummaryCombatStats summary = summaryCache.computeIfAbsent(cacheKey, key ->
                            summaryCombatStatsRepository.findByDimDateAndSourcePlayerAndTargetPlayerAndDimSkill(
                                    event.getDimDate(), event.getSourcePlayer(), event.getTargetPlayer(), event.getDimSkill()
                            ).orElseGet(() -> {
                                SummaryCombatStats newSummary = new SummaryCombatStats();
                                newSummary.setDimDate(event.getDimDate());
                                newSummary.setSourcePlayer(event.getSourcePlayer());
                                newSummary.setTargetPlayer(event.getTargetPlayer());
                                newSummary.setDimSkill(event.getDimSkill());
                                return newSummary;
                            })
                    );

                    summary.setTotalHits(summary.getTotalHits() + 1);
                    summary.setTotalDamage(summary.getTotalDamage() + event.getDamageAmount());
                    if (event.isCritical()) {
                        summary.setTotalCrits(summary.getTotalCrits() + 1);
                    }
                    if (event.getDamageAmount() > summary.getHighestHit()) {
                        summary.setHighestHit(event.getDamageAmount());
                    }
                    if (event.getDamageAmount() < summary.getLowestHit()) {
                        summary.setLowestHit(event.getDamageAmount());
                    }
                }
            }

            if (!summaryCache.isEmpty()) {
                summaryCombatStatsRepository.saveAll(summaryCache.values());
            }

            this.lastProcessedEventId = newEvents.get(newEvents.size() - 1).getEventId();

            long duration = System.currentTimeMillis() - startTime;
            log.info("Aggregation process finished in {} ms. Processed {} new events. Updated {} summary records.",
                    duration, newEvents.size(), summaryCache.size());
            return null;
        });
    }
}