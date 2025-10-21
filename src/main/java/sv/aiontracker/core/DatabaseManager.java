package sv.aiontracker.core;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseManager {

    private final JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void init() {
        try {
            // Basic health check
            Integer one = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            log.info("[DB] Health check OK (SELECT 1 -> {}).", one);

            // Ensure SQLite enforces foreign keys
            jdbcTemplate.execute("PRAGMA foreign_keys = ON");
            log.info("[DB] PRAGMA foreign_keys enforced.");

            // Log attached databases and file paths (SQLite specific)
            jdbcTemplate.query("PRAGMA database_list", rs -> {
                String name = rs.getString("name");
                String file = rs.getString("file");
                log.info("[DB] Attached database: {} -> {}", name, file);
            });
        } catch (Exception e) {
            log.error("[DB] Database initialization/health check failed.", e);
        }
    }
}
