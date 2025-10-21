package sv.aiontracker.model;

import lombok.Value;

import java.time.LocalDateTime;

/**
 * Immutable model representing a defensive action, such as a block, parry, or resist.
 */
@Value
public class DefenseEvent {

    public enum DefenseType {
        BLOCK,
        PARRY,
        RESIST,
        EVADE // Added for evasion events
    }

    LocalDateTime timestamp;   // When the event occurred
    String sourceName;         // Who performed the attack that was defended
    String targetName;         // Who defended against the attack (usually the player)
    DefenseType defenseType;   // The classification of the defense

}
