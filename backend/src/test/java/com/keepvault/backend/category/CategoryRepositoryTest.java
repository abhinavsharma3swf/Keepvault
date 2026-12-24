package com.keepvault.backend.category;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@Transactional
class CategoryRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void shouldCreateCategory() {
        // Arrange
        String submitName = "Electronics";

        // Act
        Category result = categoryRepository.create(submitName);

        // Assert
        assertThat(result.id()).isNotNull();
        assertThat(result.name()).isEqualTo(submitName);
        assertThat(result.createdAt()).isNotNull();
    }
}