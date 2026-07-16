package com.by.ai.bi.helper;

import jakarta.annotation.Resource;
import junit.framework.TestCase;
import junit.framework.TestSuite;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Unit test for simple App.
 */
@SpringBootTest
public class AppTest {

    @Resource
    private JdbcTemplate jdbcTemplate;
    @Test
    public void test() {
        Map<String, Object> result = new HashMap<>();
        try {
            // 测试连接
            String version = jdbcTemplate.queryForObject("SELECT VERSION()", String.class);
            result.put("status", "success");
            result.put("mysqlVersion", version);

            // 检查数据库是否存在
            String dbName = "bi-helper";
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.SCHEMATA WHERE SCHEMA_NAME = ?",
                    Integer.class,
                    dbName
            );
            result.put("databaseExists", count > 0);
            result.put("databaseName", dbName);

        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", e.getMessage());
            result.put("cause", e.getCause() != null ? e.getCause().getMessage() : null);
        }

    }
}
