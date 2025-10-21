package sv.aiontracker.model.db;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Represents the Date dimension table (Dim_Date).
 * Stores date components to allow for very fast filtering and grouping.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class DimDate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "date_sk")
    private Long dateSk;

    @Column(name = "full_date", unique = true, nullable = false)
    private LocalDate fullDate;

    @Column(name = "year", nullable = false)
    private int year;

    @Column(name = "month", nullable = false)
    private int month;

    @Column(name = "day", nullable = false)
    private int day;

    @Column(name = "day_of_week", nullable = false)
    private String dayOfWeek;

    public DimDate(LocalDate fullDate) {
        this.fullDate = fullDate;
        this.year = fullDate.getYear();
        this.month = fullDate.getMonthValue();
        this.day = fullDate.getDayOfMonth();
        this.dayOfWeek = fullDate.getDayOfWeek().toString();
    }
}