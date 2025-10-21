package sv.aiontracker.fx.dto;

import lombok.Value;

import java.time.LocalDateTime;

/**
 * A Data Transfer Object for displaying a single event in the UI data grid.
 * This class is designed to be a simple, immutable data carrier.
 */
@Value
public class FactEventDTO {
    LocalDateTime timestamp;
    String source;
    String target;
    String skill;
    String defenseType;
    int damage;
    int healing;
    boolean isCritical;
}
