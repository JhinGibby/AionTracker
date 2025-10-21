package sv.aiontracker.repository.db;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sv.aiontracker.model.db.DimDate;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface DimDateRepository extends JpaRepository<DimDate, Long> {

    /**
     * Finds a date dimension record by its full date.
     * This is a critical method for the ETL process to find the correct date dimension for an event.
     *
     * @param fullDate The LocalDate to find.
     * @return An Optional containing the DimDate if found, otherwise empty.
     */
    Optional<DimDate> findByFullDate(LocalDate fullDate);
}