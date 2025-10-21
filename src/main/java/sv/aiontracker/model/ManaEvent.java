package sv.aiontracker.model;

import lombok.Value;

import java.time.LocalDateTime;

/**
 * Immutable model representing a mana (MP) recovery event.
 */
@Value
public class ManaEvent {
    LocalDateTime timestamp;
    String targetName;
    String skillName;
    int amount;
}
