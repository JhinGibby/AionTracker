package sv.aiontracker.repository.db;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sv.aiontracker.model.db.DimDate;
import sv.aiontracker.model.db.DimPlayer;
import sv.aiontracker.model.db.DimSkill;
import sv.aiontracker.model.db.SummaryCombatStats;

import java.util.List;
import java.util.Optional;

@Repository
public interface SummaryCombatStatsRepository extends JpaRepository<SummaryCombatStats, Long> {

    Optional<SummaryCombatStats> findByDimDateAndSourcePlayerAndTargetPlayerAndDimSkill(
            DimDate dimDate,
            DimPlayer sourcePlayer,
            DimPlayer targetPlayer,
            DimSkill dimSkill
    );

    /**
     * Finds all summary records for a specific date.
     * This is the primary query used by the AnalyticsService to gather data for a daily summary.
     *
     * @param dimDate The date dimension to filter by.
     * @return A list of all summary records for the given date.
     */
    List<SummaryCombatStats> findAllByDimDate(DimDate dimDate);

}
