package sv.aiontracker.model;

import lombok.Value;
import java.time.LocalDateTime;

/**
 * Immutable model representing any healing action —
 * including self-heals (skills or potions), heals to other players,
 * heal-over-time ticks, and life-steal effects.
 */
@Value
public class HealingEvent {

    public enum HealingType {
        DIRECT,     // One-off heals (casted abilities, instant effects)
        HOT,        // Heal-over-time tick
        POTION,     // Consumable items
        LIFESTEAL   // Healing gained via damage dealt
    }

    LocalDateTime timestamp;   // When the heal occurred
    String sourceName;         // Who performed the heal (player/NPC)
    String targetName;         // Who received the heal
    String skillName;          // Name of ability, potion, or effect
    int amount;                // HP restored
    boolean critical;          // Whether it was a critical heal
    HealingType healingType;   // The classification of healing

    /**
     * Convenience method to check if this is a self-heal.
     */
    public boolean isSelfHeal() {
        return sourceName != null && sourceName.equalsIgnoreCase(targetName);
    }
}