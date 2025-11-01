package sv.aiontracker.model;

import lombok.Getter;

import java.util.List;

@Getter
public class LogParseResult {
    private final List<DamageEvent> damageEvents;
    private final List<HealingEvent> healingEvents;
    private final List<LootEvent> lootEvents;
    private final List<DefenseEvent> defenseEvents;
    private final List<ResourceEvent> resourceEvents;
    private final List<ManaEvent> manaEvents;
    private final List<ZoneEvent> zoneEvents;
    private final List<String> unmatchedLines;

    public LogParseResult(List<DamageEvent> damageEvents,
                          List<HealingEvent> healingEvents,
                          List<LootEvent> lootEvents,
                          List<DefenseEvent> defenseEvents,
                          List<ResourceEvent> resourceEvents,
                          List<ManaEvent> manaEvents,
                          List<ZoneEvent> zoneEvents,
                          List<String> unmatchedLines) {
        this.damageEvents = damageEvents;
        this.healingEvents = healingEvents;
        this.lootEvents = lootEvents;
        this.defenseEvents = defenseEvents;
        this.resourceEvents = resourceEvents;
        this.manaEvents = manaEvents;
        this.zoneEvents = zoneEvents;
        this.unmatchedLines = unmatchedLines;
    }
}
