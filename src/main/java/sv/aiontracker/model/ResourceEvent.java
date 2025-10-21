package sv.aiontracker.model;

import lombok.Value;

import java.time.LocalDateTime;

/**
 * Immutable model representing a resource gain or loss event.
 * This can be used for Kinah, Abyss Points, Experience, or items.
 */
@Value
public class ResourceEvent {

    public enum ResourceType {
        KINAH,
        AP,
        XP,
        ITEM
    }

    LocalDateTime timestamp;
    ResourceType resourceType;
    long amount;
    String itemName; // Only used for ITEM type

}
