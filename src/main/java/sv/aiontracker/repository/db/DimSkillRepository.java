package sv.aiontracker.repository.db;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sv.aiontracker.model.db.DimSkill;

import java.util.Optional;

@Repository
public interface DimSkillRepository extends JpaRepository<DimSkill, Long> {

    /**
     * Finds a skill by its unique name.
     * This is a critical method for the ETL process to find existing dimension records.
     *
     * @param skillName The name of the skill, effect, or item.
     * @return An Optional containing the DimSkill if found, otherwise empty.
     */
    Optional<DimSkill> findBySkillName(String skillName);
}