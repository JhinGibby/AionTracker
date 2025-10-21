package sv.aiontracker.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sv.aiontracker.fx.dto.CombatStatsDTO;
import sv.aiontracker.fx.dto.DashboardStatsDTO;
import sv.aiontracker.fx.dto.FactEventDTO;
import sv.aiontracker.model.DefenseEvent;
import sv.aiontracker.model.db.DimDate;
import sv.aiontracker.model.db.FactEvent;
import sv.aiontracker.model.db.SummaryCombatStats;
import sv.aiontracker.repository.db.DimDateRepository;
import sv.aiontracker.repository.db.FactEventRepository;
import sv.aiontracker.repository.db.SummaryCombatStatsRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final FactEventRepository factEventRepository;
    private final DimDateRepository dimDateRepository;
    private final SummaryCombatStatsRepository summaryCombatStatsRepository;

    public DashboardStatsDTO getDashboardStats() {
        long totalEvents = factEventRepository.count();
        return new DashboardStatsDTO(totalEvents);
    }

    public DashboardStatsDTO getDashboardStatsForDate(LocalDate date) {
        Optional<DimDate> dimDate = dimDateRepository.findByFullDate(date);
        if (dimDate.isEmpty()) {
            return new DashboardStatsDTO(0);
        }
        long totalEvents = factEventRepository.countByDimDate(dimDate.get());
        return new DashboardStatsDTO(totalEvents);
    }

    public List<FactEventDTO> getEventsForDate(LocalDate date) {
        Optional<DimDate> dimDate = dimDateRepository.findByFullDate(date);
        if (dimDate.isEmpty()) {
            return Collections.emptyList();
        }

        List<FactEvent> events = factEventRepository.findByDimDateOrderByTimestampAsc(dimDate.get());

        return events.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Calculates and returns the key combat statistics for a given date.
     * This method queries the pre-aggregated summary tables for maximum performance.
     */
    public CombatStatsDTO getCombatStatsForDate(LocalDate date) {
        Optional<DimDate> dimDateOpt = dimDateRepository.findByFullDate(date);
        if (dimDateOpt.isEmpty()) {
            return CombatStatsDTO.builder().build(); // Return empty DTO if no data for date
        }
        DimDate dimDate = dimDateOpt.get();

        // 1. Get pre-aggregated data from the summary table
        List<SummaryCombatStats> summaries = summaryCombatStatsRepository.findAllByDimDate(dimDate);

        long totalDamage = 0;
        long totalCrits = 0;
        long totalHits = 0;
        int highestHit = 0;

        for (SummaryCombatStats summary : summaries) {
            totalDamage += summary.getTotalDamage();
            totalCrits += summary.getTotalCrits();
            totalHits += summary.getTotalHits();
            if (summary.getHighestHit() > highestHit) {
                highestHit = summary.getHighestHit();
            }
        }

        // 2. Get combat duration from the fact table
        Optional<FactEvent> firstEvent = factEventRepository.findFirstByDimDateOrderByTimestampAsc(dimDate);
        Optional<FactEvent> lastEvent = factEventRepository.findFirstByDimDateOrderByTimestampDesc(dimDate);

        double dps = 0;
        if (firstEvent.isPresent() && lastEvent.isPresent()) {
            LocalDateTime startTime = firstEvent.get().getTimestamp();
            LocalDateTime endTime = lastEvent.get().getTimestamp();
            long durationInSeconds = Duration.between(startTime, endTime).getSeconds();

            if (durationInSeconds > 0) {
                dps = (double) totalDamage / durationInSeconds;
            }
        }

        // 3. Calculate Crit Rate
        double critRate = (totalHits > 0) ? ((double) totalCrits / totalHits) * 100.0 : 0;

        // 4. Get defensive stats
        long totalBlocks = factEventRepository.countByDimDateAndDefenseType(dimDate, DefenseEvent.DefenseType.BLOCK);
        long totalParries = factEventRepository.countByDimDateAndDefenseType(dimDate, DefenseEvent.DefenseType.PARRY);
        long totalResists = factEventRepository.countByDimDateAndDefenseType(dimDate, DefenseEvent.DefenseType.RESIST);

        // 5. Build and return the DTO
        return CombatStatsDTO.builder()
                .totalDamage(totalDamage)
                .dps(dps)
                .critRate(critRate)
                .highestHit(highestHit)
                .totalBlocks(totalBlocks)
                .totalParries(totalParries)
                .totalResists(totalResists)
                .build();
    }

    private FactEventDTO toDto(FactEvent event) {
        return new FactEventDTO(
                event.getTimestamp(),
                event.getSourcePlayer() != null ? event.getSourcePlayer().getPlayerName() : null,
                event.getTargetPlayer() != null ? event.getTargetPlayer().getPlayerName() : null,
                event.getDimSkill() != null ? event.getDimSkill().getSkillName() : null,
                event.getDefenseType() != null ? event.getDefenseType().toString() : null,
                event.getDamageAmount(),
                event.getHealingAmount(),
                event.isCritical()
        );
    }
}