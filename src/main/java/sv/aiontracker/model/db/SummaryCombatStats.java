package sv.aiontracker.model.db;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents the Summary table for combat statistics.
 * This table stores pre-aggregated data to make dashboard queries instantaneous.
 * Each row represents a unique combination of a date, a source player, a target, and a skill.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(indexes = {
        @Index(name = "idx_summary_date", columnList = "date_sk"),
        @Index(name = "idx_summary_source", columnList = "source_player_sk")
})
public class SummaryCombatStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long summaryId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "date_sk", nullable = false)
    private DimDate dimDate;

    @ManyToOne(optional = false)
    @JoinColumn(name = "source_player_sk", nullable = false)
    private DimPlayer sourcePlayer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "target_player_sk", nullable = false)
    private DimPlayer targetPlayer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "skill_sk", nullable = false)
    private DimSkill dimSkill;

    private long totalHits = 0;
    private long totalDamage = 0;
    private long totalCrits = 0;
    private int highestHit = 0;
    private int lowestHit = Integer.MAX_VALUE;

    // We can add more metrics here later, like total blocks, parries, etc.
}