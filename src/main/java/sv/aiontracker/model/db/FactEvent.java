package sv.aiontracker.model.db;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sv.aiontracker.model.DefenseEvent;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class FactEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Long eventId;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @ManyToOne
    @JoinColumn(name = "date_sk", nullable = false)
    private DimDate dimDate;

    @ManyToOne
    @JoinColumn(name = "source_player_sk")
    private DimPlayer sourcePlayer;

    @ManyToOne
    @JoinColumn(name = "target_player_sk")
    private DimPlayer targetPlayer;

    @ManyToOne
    @JoinColumn(name = "skill_sk")
    private DimSkill dimSkill;

    @ManyToOne
    @JoinColumn(name = "item_sk")
    private DimItem dimItem;

    private int damageAmount;
    private int healingAmount;
    private int mpAmount; // Added for mana recovery
    private int lootQuantity;
    private int apAmount;
    private int xpAmount;
    private long kinahAmount;
    private boolean isCritical;

    @Enumerated(EnumType.STRING)
    private DefenseEvent.DefenseType defenseType;
}