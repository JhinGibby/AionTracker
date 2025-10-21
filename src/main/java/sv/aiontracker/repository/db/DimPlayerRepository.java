package sv.aiontracker.repository.db;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sv.aiontracker.model.db.DimPlayer;

import java.util.Optional;

@Repository
public interface DimPlayerRepository extends JpaRepository<DimPlayer, Long> {

    /**
     * Finds a player by their unique name.
     * This is a critical method for the ETL process to find existing dimension records.
     *
     * @param playerName The name of the player, NPC, or mob.
     * @return An Optional containing the DimPlayer if found, otherwise empty.
     */
    Optional<DimPlayer> findByPlayerName(String playerName);
}