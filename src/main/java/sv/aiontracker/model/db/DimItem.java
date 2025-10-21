package sv.aiontracker.model.db;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents the Item dimension table (Dim_Item).
 * Stores a unique list of all looted items.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class DimItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_sk")
    private Long itemSk;

    // The unique item ID from the game logs, e.g., [item:100900523;...]
    @Column(name = "game_item_id", unique = true, nullable = false)
    private Integer gameItemId;

    // The human-readable name of the item. Can be populated later.
    @Column(name = "item_name")
    private String itemName;

    public DimItem(Integer gameItemId) {
        this.gameItemId = gameItemId;
    }
}