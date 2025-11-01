package sv.aiontracker.model;

import lombok.Value;
import java.time.LocalDateTime;

@Value
public class LootEvent {
    LocalDateTime timestamp;
    String receiverName;
    Integer itemId;      // primary identifier parsed from [item:<id>;...]
    String itemName;     // optional descriptive name (may be null)
    int quantity;
}