package com.kood.match_me.testData;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DropDatabase {
    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public void deleteUserRelatedData() {
        List<String> tableNames = getTableNames();

        try {
            String truncateStatement = "TRUNCATE TABLE " + String.join(", ", tableNames);
            jdbcTemplate.execute(truncateStatement);
        } catch (Exception e) {
            for (String tableName : tableNames) {
                try {
                    jdbcTemplate.execute("TRUNCATE TABLE " + tableName);
                } catch (Exception e1) {
                    try {
                        jdbcTemplate.execute("DELETE FROM " + tableName);
                    } catch (Exception e2) {
                        System.err.println("Failed to clear table " + tableName + ": " + e2.getMessage());
                    }
                }
            }
        }
    }

    @Transactional
    public void deleteUserRelatedTables() {
        List<String> tableNames = getTableNames();
        Collections.reverse(tableNames);

        for (String tableName : tableNames) {
            try {
                jdbcTemplate.execute("DROP TABLE IF EXISTS " + tableName + " CASCADE");
            } catch (Exception e) {
                System.err.println("Failed to drop table " + tableName + ": " + e.getMessage());
            }
        }
    }

    public List<String> getTableNames() {
        return jdbcTemplate.queryForList(
                "SELECT tablename FROM pg_tables " +
                        "WHERE schemaname = 'public' " +
                        "AND tablename != 'spatial_ref_sys' " +
                        "AND tablename NOT LIKE 'pg_%' " +
                        "AND tablename NOT LIKE 'sql_%' " +
                        "ORDER BY tablename",
                String.class
        );
    }
}
