package sv.aiontracker.fx.dto;

import lombok.Builder;
import lombok.Value;

/**
 * A Data Transfer Object for carrying aggregated combat statistics to the UI.
 * This DTO is designed to be created by the AnalyticsService and consumed by the DashboardController.
 */
@Value
@Builder
public class CombatStatsDTO {
    long totalDamage;
    double dps;
    double critRate;
    long totalBlocks;
    long totalParries;
    long totalResists;
    int highestHit;
}
