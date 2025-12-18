package com.university.lecturemanagement;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseTest implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("🔍 Testing database connection...");

        try {
            // Test database connection
            String dbName = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);
            System.out.println("✅ Connected to database: " + (dbName != null ? dbName : "Unknown"));

            // Get MySQL version
            String version = jdbcTemplate.queryForObject("SELECT VERSION()", String.class);
            System.out.println("📋 MySQL Version: " + version);

            // Check current user
            String currentUser = jdbcTemplate.queryForObject("SELECT CURRENT_USER()", String.class);
            System.out.println("👤 Connected as: " + currentUser);

            // Count tables in the database
            Integer tableCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE()",
                    Integer.class
            );
            System.out.println("📊 Total tables: " + tableCount);

            // List all tables if any exist
            if (tableCount > 0) {
                System.out.println("\n📋 List of tables:");
                jdbcTemplate.query(
                        "SELECT table_name FROM information_schema.tables WHERE table_schema = DATABASE() ORDER BY table_name",
                        (rs, rowNum) -> {
                            System.out.println("  - " + rs.getString("table_name"));
                            return null;
                        }
                );
            } else {
                System.out.println("\n💡 No tables yet. Spring Boot will create them automatically.");
            }

            // Test with a simple query
            try {
                jdbcTemplate.execute("SELECT 1");
                System.out.println("\n✅ Database connection test passed!");
            } catch (Exception e) {
                System.out.println("\n⚠️  Simple query failed: " + e.getMessage());
            }

        } catch (Exception e) {
            System.out.println("\n❌ Database connection test FAILED!");
            System.out.println("Error: " + e.getMessage());
            System.out.println("\n🔧 Troubleshooting:");
            System.out.println("1. Check if MySQL is running");
            System.out.println("2. Verify credentials in application-dev.yml");
            System.out.println("3. Try connecting manually:");
            System.out.println("   mysql -u university_user -puniversity123 university_management");
            System.out.println("4. Check if user has proper privileges");
            throw e; // Re-throw to stop application if DB connection fails
        }

        System.out.println("\n🚀 Application starting...");
        System.out.println("📍 Access at: http://localhost:8080");
        System.out.println("👤 Default users:");
        System.out.println("   Admin: admin/admin123");
        System.out.println("   Lecturer: lecturer1/lecturer123");
        System.out.println("   Student: student1/student123");
    }
}