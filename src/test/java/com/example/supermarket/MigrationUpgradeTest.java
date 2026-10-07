package com.example.supermarket;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers(disabledWithoutDocker = true)
class MigrationUpgradeTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Test
    void keepsExistingRelationsAndAdvancesIdentitySequences() {
        var datasource = new DriverManagerDataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        Flyway.configure().dataSource(datasource).locations("classpath:db/migration").target("1").load().migrate();
        JdbcTemplate jdbc = new JdbcTemplate(datasource);

        UUID user = UUID.randomUUID();
        UUID category = UUID.randomUUID();
        UUID product = UUID.randomUUID();
        UUID cartItem = UUID.randomUUID();
        UUID order = UUID.randomUUID();
        UUID orderItem = UUID.randomUUID();
        jdbc.update("INSERT INTO users(id,email,password_hash,created_at) VALUES (?, 'old@example.com', 'hash', now())", user);
        jdbc.update("INSERT INTO user_roles(user_id,role_id) VALUES (?, 1)", user);
        jdbc.update("INSERT INTO categories(id,name) VALUES (?, 'Lácteos')", category);
        jdbc.update("INSERT INTO products(id,category_id,name,price,stock) VALUES (?, ?, 'Leche', 2.50, 3)", product, category);
        jdbc.update("INSERT INTO cart_items(id,user_id,product_id,quantity) VALUES (?, ?, ?, 2)", cartItem, user, product);
        jdbc.update("INSERT INTO orders(id,user_id,status,total,created_at) VALUES (?, ?, 'PLACED', 5.00, now())", order, user);
        jdbc.update("INSERT INTO order_items(id,order_id,product_id,product_name,quantity,unit_price,subtotal) " +
            "VALUES (?, ?, ?, 'Leche', 2, 2.50, 5.00)", orderItem, order, product);

        Flyway.configure().dataSource(datasource).locations("classpath:db/migration").load().migrate();

        Integer related = jdbc.queryForObject("""
            SELECT count(*) FROM order_items oi
            JOIN orders o ON o.id = oi.order_id
            JOIN users u ON u.id = o.user_id
            JOIN products p ON p.id = oi.product_id
            JOIN categories c ON c.id = p.category_id
            JOIN cart_items ci ON ci.user_id = u.id AND ci.product_id = p.id
            JOIN user_roles ur ON ur.user_id = u.id
            WHERE u.email = 'old@example.com' AND c.name = 'Lácteos' AND ur.role_id = 1
            """, Integer.class);
        assertThat(related).isEqualTo(1);
        for (String table : new String[]{"roles", "users", "categories", "products", "cart_items", "orders", "order_items"}) {
            String type = jdbc.queryForObject("SELECT data_type FROM information_schema.columns WHERE table_name = ? AND column_name = 'id'", String.class, table);
            assertThat(type).isEqualTo("integer");
        }
        String priceType = jdbc.queryForObject("SELECT data_type FROM information_schema.columns WHERE table_name = 'products' AND column_name = 'price'", String.class);
        assertThat(priceType).isEqualTo("real");
        jdbc.update("INSERT INTO categories(name) VALUES ('Nueva')");
        assertThat(jdbc.queryForObject("SELECT id FROM categories WHERE name = 'Nueva'", Integer.class)).isEqualTo(2);
    }
}
