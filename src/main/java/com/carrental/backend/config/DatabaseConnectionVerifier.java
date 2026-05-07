package com.carrental.backend.config;

import com.carrental.backend.mapper.DatabaseHealthMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConnectionVerifier implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseConnectionVerifier.class);

    private final DatabaseHealthMapper databaseHealthMapper;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseConnectionVerifier(DatabaseHealthMapper databaseHealthMapper, JdbcTemplate jdbcTemplate) {
        this.databaseHealthMapper = databaseHealthMapper;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        String currentDatabase = databaseHealthMapper.selectCurrentDatabase();
        String version = databaseHealthMapper.selectDatabaseVersion();
        ensureRentOrderStatusColumn(currentDatabase);

        log.info("MyBatis database connection successful.");
        log.info("Current catalog: {}", currentDatabase);
        log.info("Database version: {}", version);
    }

    private void ensureRentOrderStatusColumn(String databaseName) {
        Integer count = jdbcTemplate.queryForObject("""
            SELECT COUNT(*)
            FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = ?
              AND TABLE_NAME = 'rentorder'
              AND COLUMN_NAME = 'status'
            """, Integer.class, databaseName);
        if (count != null && count > 0) {
            return;
        }

        jdbcTemplate.execute("""
            ALTER TABLE rentorder
            ADD COLUMN status TINYINT NOT NULL DEFAULT 1 COMMENT '订单状态：1待交车，2待还车，3已完成'
            """);
        jdbcTemplate.update("UPDATE rentorder SET status = 3 WHERE id BETWEEN 1 AND 20");
        jdbcTemplate.update("UPDATE rentorder SET status = 2 WHERE id BETWEEN 21 AND 35");
        jdbcTemplate.update("UPDATE rentorder SET status = 1 WHERE id >= 36");
        log.info("Added rentorder.status column and initialized employee workbench order statuses.");
    }
}
