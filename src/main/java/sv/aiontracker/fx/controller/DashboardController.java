package sv.aiontracker.fx.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import sv.aiontracker.fx.dto.CombatStatsDTO;
import sv.aiontracker.fx.dto.DashboardStatsDTO;
import sv.aiontracker.fx.dto.FactEventDTO;
import sv.aiontracker.service.AnalyticsService;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Component
@Slf4j
@RequiredArgsConstructor
public class DashboardController {

    private final AnalyticsService analyticsService;

    //<editor-fold desc="@FXML Fields">
    @FXML private Label totalEventsLabel;
    @FXML private DatePicker datePicker;
    @FXML private TableView<FactEventDTO> eventTable;
    @FXML private Label totalDamageLabel;
    @FXML private Label dpsLabel;
    @FXML private Label critRateLabel;
    @FXML private Label highestHitLabel;
    @FXML private Label blocksLabel;
    @FXML private Label parriesLabel;
    @FXML private Label resistsLabel;

    // Filters
    @FXML private ComboBox<String> eventTypeFilter;
    @FXML private TextField searchField;
    @FXML private CheckBox critOnlyCheck;
    @FXML private CheckBox damageOnlyCheck;
    @FXML private CheckBox healingOnlyCheck;
    //</editor-fold>

    private final ObservableList<FactEventDTO> masterEvents = FXCollections.observableArrayList();
    private FilteredList<FactEventDTO> filteredEvents;

    private record DailyAnalyticsResult(DashboardStatsDTO stats, CombatStatsDTO combatStats, List<FactEventDTO> events) {}

    @FXML
    void onLoadStatsClicked(ActionEvent event) {
        totalEventsLabel.setText("Loading...");
        DashboardStatsDTO stats = analyticsService.getDashboardStats();
        totalEventsLabel.setText(String.format("Total Events in Database (All Time): %,d", stats.getTotalEvents()));
        masterEvents.clear();
        if (filteredEvents != null) eventTable.setItems(filteredEvents);
        clearStatsLabels();
    }

    @FXML
    public void initialize() {
        // Setup filtering lists
        filteredEvents = new FilteredList<>(masterEvents, e -> true);
        SortedList<FactEventDTO> sorted = new SortedList<>(filteredEvents);
        sorted.comparatorProperty().bind(eventTable.comparatorProperty());
        eventTable.setItems(sorted);

        // Initialize filter controls
        eventTypeFilter.getItems().setAll("All", "Damage", "Healing", "Defense", "Other");
        eventTypeFilter.getSelectionModel().selectFirst();

        // Listeners to update predicate
        eventTypeFilter.valueProperty().addListener((obs, ov, nv) -> updateFilterPredicate());
        searchField.textProperty().addListener((obs, ov, nv) -> updateFilterPredicate());
        critOnlyCheck.selectedProperty().addListener((obs, ov, nv) -> updateFilterPredicate());
        damageOnlyCheck.selectedProperty().addListener((obs, ov, nv) -> updateFilterPredicate());
        healingOnlyCheck.selectedProperty().addListener((obs, ov, nv) -> updateFilterPredicate());

        datePicker.setValue(LocalDate.now());
        datePicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                loadStatsForDate(newValue);
            }
        });
        loadStatsForDate(datePicker.getValue());
    }

    private void updateFilterPredicate() {
        final String type = eventTypeFilter.getValue();
        final String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        final boolean critOnly = critOnlyCheck.isSelected();
        final boolean dmgOnly = damageOnlyCheck.isSelected();
        final boolean healOnly = healingOnlyCheck.isSelected();

        filteredEvents.setPredicate(e -> {
            if (e == null) return false;

            // Type filter
            String inferredType = inferType(e);
            if (!Objects.equals(type, "All") && !Objects.equals(type, inferredType)) {
                return false;
            }

            // Crit filter
            if (critOnly && !e.isCritical()) return false;

            // Damage/Healing toggles
            if (dmgOnly && e.getDamage() <= 0) return false;
            if (healOnly && e.getHealing() <= 0) return false;

            // Text search across source/target/skill
            if (!query.isEmpty()) {
                String src = e.getSource() == null ? "" : e.getSource().toLowerCase(Locale.ROOT);
                String tgt = e.getTarget() == null ? "" : e.getTarget().toLowerCase(Locale.ROOT);
                String skl = e.getSkill() == null ? "" : e.getSkill().toLowerCase(Locale.ROOT);
                if (!(src.contains(query) || tgt.contains(query) || skl.contains(query))) {
                    return false;
                }
            }
            return true;
        });
    }

    private String inferType(FactEventDTO e) {
        if (e.getDamage() > 0) return "Damage";
        if (e.getHealing() > 0) return "Healing";
        if (e.getDefenseType() != null && !e.getDefenseType().isBlank()) return "Defense";
        return "Other";
    }

    private void loadStatsForDate(LocalDate date) {
        // 1. Update UI to show loading state
        totalEventsLabel.setText(String.format("Loading stats for %s...", date));
        masterEvents.clear();
        clearStatsLabels();

        // 2. Create a background task to fetch data
        Task<DailyAnalyticsResult> analyticsTask = new Task<>() {
            @Override
            protected DailyAnalyticsResult call() throws Exception {
                DashboardStatsDTO stats = analyticsService.getDashboardStatsForDate(date);
                CombatStatsDTO combatStats = analyticsService.getCombatStatsForDate(date);
                List<FactEventDTO> events = analyticsService.getEventsForDate(date);
                return new DailyAnalyticsResult(stats, combatStats, events);
            }
        };

        analyticsTask.setOnSucceeded(workerStateEvent -> {
            DailyAnalyticsResult result = analyticsTask.getValue();
            updateUIWithResults(date, result);
        });

        analyticsTask.setOnFailed(workerStateEvent -> {
            log.error("Failed to load analytics data for date: {}", date, analyticsTask.getException());
            totalEventsLabel.setText(String.format("Error loading data for %s.", date));
        });

        new Thread(analyticsTask).start();
    }

    private void updateUIWithResults(LocalDate date, DailyAnalyticsResult result) {
        totalEventsLabel.setText(String.format("Total Events for %s: %,d", date, result.stats().getTotalEvents()));
        masterEvents.setAll(result.events());
        updateFilterPredicate();

        CombatStatsDTO combatStats = result.combatStats();
        totalDamageLabel.setText(String.format("%,d", combatStats.getTotalDamage()));
        dpsLabel.setText(String.format("%.2f", combatStats.getDps()));
        critRateLabel.setText(String.format("%.2f%%", combatStats.getCritRate()));
        highestHitLabel.setText(String.format("%,d", combatStats.getHighestHit()));
        blocksLabel.setText(String.format("%,d", combatStats.getTotalBlocks()));
        parriesLabel.setText(String.format("%,d", combatStats.getTotalParries()));
        resistsLabel.setText(String.format("%,d", combatStats.getTotalResists()));
    }

    private void clearStatsLabels() {
        totalDamageLabel.setText("-");
        dpsLabel.setText("-");
        critRateLabel.setText("-");
        highestHitLabel.setText("-");
        blocksLabel.setText("-");
        parriesLabel.setText("-");
        resistsLabel.setText("-");
    }
}
