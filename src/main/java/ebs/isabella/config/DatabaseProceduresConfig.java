package ebs.isabella.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DatabaseProceduresConfig {

    @Bean
    CommandLineRunner initDatabaseComponents(JdbcTemplate jdbcTemplate) {
        return args -> {
            // 1. Create the View
            // Note: H2 syntax for view with product name, qty, amount and sale_date
            String createViewSql = 
                "CREATE OR REPLACE VIEW sales_summary AS " +
                "SELECT " +
                "    p.name AS product_name, " +
                "    SUM(sd.quantity) AS total_quantity_sold, " +
                "    SUM(sd.subtotal) AS total_amount_generated, " +
                "    s.sale_date " +
                "FROM product p " +
                "JOIN sale_detail sd ON p.id = sd.product_id " +
                "JOIN sale s ON s.id = sd.sale_id " +
                "GROUP BY p.name, s.sale_date";
            
            jdbcTemplate.execute(createViewSql);
            System.out.println("Database View 'sales_summary' created/updated.");

            // 2. Create the Stored Procedure Alias
            // We point it to the Java method we created
            String createProcedureSql = 
                "CREATE ALIAS IF NOT EXISTS RECORD_SALE FOR \"ebs.isabella.util.H2Procedures.record_sale\"";
            
            jdbcTemplate.execute(createProcedureSql);
            System.out.println("Stored Procedure Alias 'RECORD_SALE' created.");
        };
    }
}
