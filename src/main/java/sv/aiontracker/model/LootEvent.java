package sv.aiontracker.model;

import lombok.Value;
import java.time.LocalDateTime;

@Value
public class LootEvent {
    LocalDateTime timestamp;
    String receiverName;
    String itemName;
    int quantity;
}