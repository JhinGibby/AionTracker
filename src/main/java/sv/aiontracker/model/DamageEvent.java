package sv.aiontracker.model;

import lombok.Value;
import java.time.LocalDateTime;

@Value
public class DamageEvent {
    LocalDateTime timestamp;
    String sourceName;
    String targetName;
    String skillName;
    int damageAmount;
    boolean critical;
}