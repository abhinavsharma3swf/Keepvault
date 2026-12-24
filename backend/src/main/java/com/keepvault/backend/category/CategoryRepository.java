package com.keepvault.backend.category;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository

public class CategoryRepository {
    private final JdbcClient jdbcClient;

    public CategoryRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<Category> findAll() {
        return jdbcClient.sql("""
                SELECT id, name, created_at
                FROM categories
                ORDER BY name
                """)
                .query(Category.class)
                .list();
    }

    public Optional<Category> findById(UUID id) {
        return jdbcClient.sql("""
                SELECT id, name, created_at
                FROM categories
                WHERE id = :id /*:id is a named SQL parameter.*/
                """)
                .param("id", id) /*.param("id", id) binds the Java value to that parameter.*/
                .query(Category.class)
                .optional(); /* Optional value */
    }

    public Category create(String submitName) {
        return jdbcClient.sql("""
            INSERT INTO categories (name)
            VALUES (:submitName)
            RETURNING id, name, created_at
            """)
                .param("submitName", submitName)
                .query(Category.class)
                .single();
    }

    public Optional<Category> update(UUID id, String submitName) {
        return jdbcClient.sql("""
            UPDATE categories
            SET name = :submitName
            WHERE id = :id
            RETURNING id, name, created_at
            """)
                .param("submitName", submitName)
                .param("id", id)
                .query(Category.class)
                .optional();
    }

    public boolean delete(UUID id) {
        int affectedRows = jdbcClient.sql("""
            DELETE FROM categories
            WHERE id = :id
            """)
                .param("id", id)
                .update();

        return affectedRows > 0;
    }

    public Optional<Category> findByName(String name) {
        return jdbcClient.sql("""
                    SELECT id, name, created_at
                    FROM categories
                    WHERE name = :name
                    """)
                .param("name", name)
                .query(Category.class)
                .optional();
    }
}
