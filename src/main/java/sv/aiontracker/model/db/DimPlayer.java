package sv.aiontracker.model.db;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents the Player dimension table (Dim_Player).
 * Stores a unique list of every player, NPC, or mob involved in an event.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class DimPlayer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "player_sk")
    private Long playerSk;

    @Column(name = "player_name", unique = true, nullable = false)
    private String playerName;

    public DimPlayer(String playerName) {
        this.playerName = playerName;
    }
}