package sv.aiontracker.core;

import sv.aiontracker.model.*;
import sv.aiontracker.model.DefenseEvent.DefenseType;
import sv.aiontracker.model.HealingEvent.HealingType;
import sv.aiontracker.model.ResourceEvent.ResourceType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogParser {

    private final String characterName;

    public LogParser(String characterName) {
        this.characterName = characterName;
    }

    // ==== INFRASTRUCTURE Patterns ====
    private static final Pattern LOG_LINE_PATTERN = Pattern.compile("^(?<timestamp>\\d{4}\\.\\d{2}\\.\\d{2} \\d{2}:\\d{2}:\\d{2}) : (?<message>.*)$" );
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm:ss");

    // ==== EVENT Patterns ====
    private static final Pattern DMG_BY_USING = Pattern.compile("^(?:Critical Hit!\\s+)?(?<source>[\\w'\\.-]+(?:\\s[\\w'\\.-]+)*) inflicted (?<amount>[\\d,]+) damage on (?<target>[\\w'\\.-]+(?:\\s[\\w'\\.-]+)*) by using (?<skill>.+?)\\.$");
    private static final Pattern DMG_RECEIVED = Pattern.compile("^(?:Critical Hit!\\s+)?You received (?<amount>[\\d,]+) damage from (?<source>[\\w'\\.-]+(?:\\s[\\w'\\.-]+)*)\\.$");
    private static final Pattern DMG_SIMPLE = Pattern.compile("^(?:Critical Hit!\\s+)?(?<source>[\\w'\\.-]+(?:\\s[\\w'\\.-]+)*) inflicted (?<amount>[\\d,]+) damage on (?<target>[\\w'\\.-]+(?:\\s[\\w'\\.-]+)*)\\.$");
    private static final Pattern DMG_RECEIVED_EFFECT = Pattern.compile("^(?<target>[\\w'\\.-]+(?:\\s[\\w'\\.-]+)*) received (?<amount>[\\d,]+) damage due to the effect of (?<effect>.+?)\\.$");
    private static final Pattern HEAL_YOU_RESTORED = Pattern.compile("^You restored (?<amount>[\\d,]+) of (?<target>[\\w'\\.-]+(?:\\s[\\w'\\.-]+)*)'s HP by using (?<skill>.+?)\\.$");
    private static final Pattern HEAL_TARGET_RECOVERED_BECAUSE = Pattern.compile("^(?<target>[\\w'\\.-]+(?:\\s[\\w'\\.-]+)*) recovered (?<amount>[\\d,]+) HP because (?<source>[\\w'\\.-]+(?:\\s[\\w'\\.-]+)*) used (?<skill>.+?)\\.$");
    private static final Pattern HEAL_TARGET_RECOVERED_BY_USING = Pattern.compile("^(?<target>[\\w'\\.-]+(?:\\s[\\w'\\.-]+)*) recovered (?<amount>[\\d,]+) HP by using (?<skill>.+?)\\.$");
    private static final Pattern HEAL_POTION = Pattern.compile("^(?<target>[\\w'\\.-]+(?:\\s[\\w'\\.-]+)*) recovered (?<amount>[\\d,]+) HP due to the effect of (?<skill>.+?)\\.$");
    private static final Pattern DEFENSE_PARRY = Pattern.compile("^You have parried (?<source>[\\w'\\.-]+(?:\\s[\\w'\\.-]+)*)'s attack\\.$");
    private static final Pattern DEFENSE_BLOCK = Pattern.compile("^You have blocked (?<source>[\\w'\\.-]+(?:\\s[\\w'\\.-]+)*)'s attack\\.$");
    private static final Pattern DEFENSE_EVADE = Pattern.compile("^You evaded (?<source>[\\w'\\.-]+(?:\\s[\\w'\\.-]+)*)'s attack\\.$");
    private static final Pattern DEFENSE_RESIST = Pattern.compile("^You have resisted the effect of (?<skill>.+?)\\.$");
    private static final Pattern LOOT_ACQUIRED = Pattern.compile("^You have acquired (?:(?<qty>\\d+) )?\\[item:(?<id>\\d+);ver\\d+;.*?\\](?:\\(s\\))?\\.$");
    private static final Pattern LOOT_RECEIVED = Pattern.compile("^\\[item:(?<id>\\d+);ver\\d+;.*?\\] has been received(?: by (?<receiver>.+?))?\\.$");
    private static final Pattern RESOURCE_KINAH_EARNED = Pattern.compile("^You have earned (?<amount>[\\d,]+) Kinah\\.$");
    private static final Pattern RESOURCE_KINAH_SPENT = Pattern.compile("^You spent (?<amount>[\\d,]+) Kinah\\.$");
    private static final Pattern RESOURCE_AP_GAINED = Pattern.compile("^You have gained (?<amount>[\\d,]+) Abyss Points\\.$");
    private static final Pattern RESOURCE_XP_GAINED = Pattern.compile("^You have gained (?<amount>[\\d,]+) XP from (?<source>.+?)(?: \\(Energy of Repose [\\d,]+\\))?\\.$");
    private static final Pattern MANA_RECOVERED_SKILL = Pattern.compile("^You recovered (?<amount>[\\d,]+) MP after using (?<skill>.+?)\\.$");
    private static final Pattern MANA_RECOVERED_EFFECT = Pattern.compile("^You recovered (?<amount>[\\d,]+) MP due to the effect of (?<skill>.+?)\\.$");
    private static final Pattern ZONE_ENTERED = Pattern.compile("^You have entered (?<zone>.+?)\\.$");
    private static final Pattern ZONE_LEFT = Pattern.compile("^You have left (?<zone>.+?)\\.$");

    // ==== IGNORE Patterns (noise/system/chat) ====
    private static final Pattern IGNORE_CHAT_CHANNEL = Pattern.compile("^\\[[0-9]+\\.[A-Za-z]+\\].*");
    private static final Pattern IGNORE_SYSTEM_BANNER = Pattern.compile("^:: .*$");
    private static final Pattern IGNORE_HINT = Pattern.compile("^Hint: .*$");
    private static final Pattern IGNORE_JOINED_CHANNEL = Pattern.compile("^You have joined the .+ channel\\.$");
    private static final Pattern IGNORE_CONNECTION = Pattern.compile("^You changed the connection status to .+\\.$");
    private static final Pattern IGNORE_BROKER_PAYMENT = Pattern.compile("^You have payment\\(s\\) to collect at the Broker\\.$");

    public LogParseResult parse(List<String> logLines) {
        List<DamageEvent> damageEvents = new ArrayList<>();
        List<HealingEvent> healingEvents = new ArrayList<>();
        List<LootEvent> lootEvents = new ArrayList<>();
        List<DefenseEvent> defenseEvents = new ArrayList<>();
        List<ResourceEvent> resourceEvents = new ArrayList<>();
        List<ManaEvent> manaEvents = new ArrayList<>();
        List<ZoneEvent> zoneEvents = new ArrayList<>();
        List<String> unmatchedLines = new ArrayList<>();

        for (String raw : logLines) {
            String line = raw.trim();
            if (line.isEmpty()) continue;

            Matcher lineMatcher = LOG_LINE_PATTERN.matcher(line);
            if (!lineMatcher.matches()) {
                unmatchedLines.add("Malformed line (no timestamp): " + line);
                continue;
            }

            String timestampStr = lineMatcher.group("timestamp");
            String message = lineMatcher.group("message");
            LocalDateTime timestamp;

            try {
                timestamp = LocalDateTime.parse(timestampStr, TIMESTAMP_FORMATTER);
            } catch (DateTimeParseException e) {
                unmatchedLines.add("Failed to parse timestamp: " + timestampStr);
                continue;
            }

            boolean matched = parseDamage(message, timestamp, damageEvents, unmatchedLines) ||
                    parseHealing(message, timestamp, healingEvents, unmatchedLines) ||
                    parseDefense(message, timestamp, defenseEvents, unmatchedLines) ||
                    parseResource(message, timestamp, resourceEvents, unmatchedLines) ||
                    parseMana(message, timestamp, manaEvents, unmatchedLines) ||
                    parseLoot(message, timestamp, lootEvents, unmatchedLines) ||
                    parseZone(message, timestamp, zoneEvents);

            if (!matched) {
                unmatchedLines.add(line);
            }
        }
        return new LogParseResult(damageEvents, healingEvents, lootEvents, defenseEvents, resourceEvents, manaEvents, zoneEvents, unmatchedLines);
    }

    private boolean parseResource(String line, LocalDateTime timestamp, List<ResourceEvent> resourceEvents, List<String> unmatchedLines) {
        Matcher m;

        m = RESOURCE_KINAH_EARNED.matcher(line);
        if (m.matches()) {
            resourceEvents.add(new ResourceEvent(timestamp, ResourceType.KINAH, parseAmount(m.group("amount"), unmatchedLines), null));
            return true;
        }

        m = RESOURCE_KINAH_SPENT.matcher(line);
        if (m.matches()) {
            resourceEvents.add(new ResourceEvent(timestamp, ResourceType.KINAH, -parseAmount(m.group("amount"), unmatchedLines), null));
            return true;
        }

        m = RESOURCE_AP_GAINED.matcher(line);
        if (m.matches()) {
            resourceEvents.add(new ResourceEvent(timestamp, ResourceType.AP, parseAmount(m.group("amount"), unmatchedLines), null));
            return true;
        }

        m = RESOURCE_XP_GAINED.matcher(line);
        if (m.matches()) {
            resourceEvents.add(new ResourceEvent(timestamp, ResourceType.XP, parseAmount(m.group("amount"), unmatchedLines), null));
            return true;
        }

        return false;
    }

    private boolean parseMana(String line, LocalDateTime timestamp, List<ManaEvent> manaEvents, List<String> unmatchedLines) {
        Matcher m;

        m = MANA_RECOVERED_SKILL.matcher(line);
        if (m.matches()) {
            manaEvents.add(new ManaEvent(timestamp, characterName, m.group("skill"), (int) parseAmount(m.group("amount"), unmatchedLines)));
            return true;
        }

        m = MANA_RECOVERED_EFFECT.matcher(line);
        if (m.matches()) {
            manaEvents.add(new ManaEvent(timestamp, characterName, m.group("skill"), (int) parseAmount(m.group("amount"), unmatchedLines)));
            return true;
        }

        return false;
    }

    private boolean parseDefense(String line, LocalDateTime timestamp, List<DefenseEvent> defenseEvents, List<String> unmatchedLines) {
        Matcher m;

        m = DEFENSE_PARRY.matcher(line);
        if (m.matches()) {
            defenseEvents.add(new DefenseEvent(timestamp, m.group("source"), characterName, DefenseType.PARRY));
            return true;
        }

        m = DEFENSE_BLOCK.matcher(line);
        if (m.matches()) {
            defenseEvents.add(new DefenseEvent(timestamp, m.group("source"), characterName, DefenseType.BLOCK));
            return true;
        }

        m = DEFENSE_EVADE.matcher(line);
        if (m.matches()) {
            defenseEvents.add(new DefenseEvent(timestamp, m.group("source"), characterName, DefenseType.EVADE));
            return true;
        }

        m = DEFENSE_RESIST.matcher(line);
        if (m.matches()) {
            defenseEvents.add(new DefenseEvent(timestamp, null, characterName, DefenseType.RESIST));
            return true;
        }

        return false;
    }

    private boolean parseDamage(String line, LocalDateTime timestamp, List<DamageEvent> damageEvents, List<String> unmatchedLines) {
        Matcher m;

        m = DMG_BY_USING.matcher(line);
        if (m.matches()) {
            damageEvents.add(new DamageEvent(timestamp, m.group("source"), m.group("target"), m.group("skill"), (int) parseAmount(m.group("amount"), unmatchedLines), line.startsWith("Critical Hit!")));
            return true;
        }

        m = DMG_RECEIVED.matcher(line);
        if (m.matches()) {
            damageEvents.add(new DamageEvent(timestamp, m.group("source"), characterName, null, (int) parseAmount(m.group("amount"), unmatchedLines), line.startsWith("Critical Hit!")));
            return true;
        }

        m = DMG_SIMPLE.matcher(line);
        if (m.matches()) {
            damageEvents.add(new DamageEvent(timestamp, m.group("source"), m.group("target"), null, (int) parseAmount(m.group("amount"), unmatchedLines), line.startsWith("Critical Hit!")));
            return true;
        }

        m = DMG_RECEIVED_EFFECT.matcher(line);
        if (m.matches()) {
            damageEvents.add(new DamageEvent(timestamp, null, m.group("target"), m.group("effect"), (int) parseAmount(m.group("amount"), unmatchedLines), false));
            return true;
        }

        return false;
    }

    private boolean parseHealing(String line, LocalDateTime timestamp, List<HealingEvent> healingEvents, List<String> unmatchedLines) {
        Matcher m;

        m = HEAL_YOU_RESTORED.matcher(line);
        if (m.matches()) {
            healingEvents.add(new HealingEvent(timestamp, characterName, m.group("target"), m.group("skill"), (int) parseAmount(m.group("amount"), unmatchedLines), false, HealingType.DIRECT));
            return true;
        }

        m = HEAL_TARGET_RECOVERED_BECAUSE.matcher(line);
        if (m.matches()) {
            healingEvents.add(new HealingEvent(timestamp, m.group("source"), m.group("target"), m.group("skill"), (int) parseAmount(m.group("amount"), unmatchedLines), false, HealingType.DIRECT));
            return true;
        }

        m = HEAL_TARGET_RECOVERED_BY_USING.matcher(line);
        if (m.matches()) {
            healingEvents.add(new HealingEvent(timestamp, m.group("target"), m.group("target"), m.group("skill"), (int) parseAmount(m.group("amount"), unmatchedLines), false, HealingType.DIRECT));
            return true;
        }

        m = HEAL_POTION.matcher(line);
        if (m.matches()) {
            healingEvents.add(new HealingEvent(timestamp, m.group("target"), m.group("target"), m.group("skill"), (int) parseAmount(m.group("amount"), unmatchedLines), false, HealingType.POTION));
            return true;
        }

        return false;
    }

    private boolean parseLoot(String line, LocalDateTime timestamp, List<LootEvent> lootEvents, List<String> unmatchedLines) {
        Matcher m;

        m = LOOT_ACQUIRED.matcher(line);
        if (m.matches()) {
            int qty = (int) (m.group("qty") != null ? parseAmount(m.group("qty"), unmatchedLines) : 1);
            int id = Integer.parseInt(m.group("id"));
            lootEvents.add(new LootEvent(timestamp, characterName, id, null, qty));
            return true;
        }

        m = LOOT_RECEIVED.matcher(line);
        if (m.matches()) {
            int id = Integer.parseInt(m.group("id"));
            String receiver = m.group("receiver") != null ? m.group("receiver") : characterName;
            lootEvents.add(new LootEvent(timestamp, receiver, id, null, 1));
            return true;
        }

        return false;
    }

    private boolean parseZone(String line, LocalDateTime timestamp, List<ZoneEvent> zoneEvents) {
        Matcher m = ZONE_ENTERED.matcher(line);
        if (m.matches()) {
            zoneEvents.add(new ZoneEvent(timestamp, m.group("zone"), true));
            return true;
        }
        m = ZONE_LEFT.matcher(line);
        if (m.matches()) {
            zoneEvents.add(new ZoneEvent(timestamp, m.group("zone"), false));
            return true;
        }
        return false;
    }

    private long parseAmount(String amountStr, List<String> unmatchedLines) {
        if (amountStr == null) return 0;
        try {
            String cleaned = amountStr.replaceAll("[^\\d]", "");
            return cleaned.isEmpty() ? 0 : Long.parseLong(cleaned);
        } catch (NumberFormatException e) {
            unmatchedLines.add("Failed to parse amount: " + amountStr);
            return 0;
        }
    }
}