package sv.aiontracker.repository.db;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sv.aiontracker.model.db.DimItem;

import java.util.Optional;

@Repository
public interface DimItemRepository extends JpaRepository<DimItem, Long> {

    /**
     * Finds an item by its unique in-game ID.
     * This is a critical method for the ETL process to find existing dimension records.
     *
     * @param gameItemId The unique ID of the item from the game logs.
     * @return An Optional containing the DimItem if found, otherwise empty.
     */
    Optional<DimItem> findByGameItemId(Integer gameItemId);
}