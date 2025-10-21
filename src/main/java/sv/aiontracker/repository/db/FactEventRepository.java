package sv.aiontracker.repository.db;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sv.aiontracker.model.DefenseEvent;
import sv.aiontracker.model.db.DimDate;
import sv.aiontracker.model.db.FactEvent;

import java.util.List;
import java.util.Optional;

@Repository
public interface FactEventRepository extends JpaRepository<FactEvent, Long> {

    long countByDimDate(DimDate dimDate);

    List<FactEvent> findByDimDateOrderByTimestampAsc(DimDate dimDate);

    List<FactEvent> findAllByEventIdGreaterThan(Long lastProcessedId);

    Optional<FactEvent> findFirstByDimDateOrderByTimestampAsc(DimDate dimDate);

    Optional<FactEvent> findFirstByDimDateOrderByTimestampDesc(DimDate dimDate);

    long countByDimDateAndDefenseType(DimDate dimDate, DefenseEvent.DefenseType defenseType);

}