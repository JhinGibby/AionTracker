package sv.aiontracker.model.db;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents the Skill dimension table (Dim_Skill).
 * Stores a unique list of every skill, effect, or item name encountered.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class DimSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "skill_sk")
    private Long skillSk;

    @Column(name = "skill_name", unique = true, nullable = false)
    private String skillName;

    public DimSkill(String skillName) {
        this.skillName = skillName;
    }
}