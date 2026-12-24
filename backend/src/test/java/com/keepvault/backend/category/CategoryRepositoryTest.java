package com.keepvault.backend.category;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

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

    @Test
    void shouldFindAllCategories() {
        //Arrange
        categoryRepository.create("Electronics");
        categoryRepository.create("Cycling");

        //Act
        List<Category> result = categoryRepository.findAll();

        //Assert
        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(Category::name)
                .containsExactly("Cycling", "Electronics");
    }

    @Test
    void shouldFindCategoryById() {

        //Arrange
        Category category = categoryRepository.create("Electronics");

        //Act
        Optional<Category> result = categoryRepository.findById(category.id());

        //Assert
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(category);
    }

    @Test
    void shouldUpdateCategory() {
        //Arrange
        Category category = categoryRepository.create("Electronics");
        String submitName = "Cycling";

        //Act
        Optional<Category> result = categoryRepository.update(category.id(), submitName);

        //Assert
        assertThat(result).isPresent();
        assertThat(result.get().name()).isEqualTo(submitName);
        assertThat(result.get().id()).isEqualTo(category.id());
        assertThat(result.get().createdAt()).isEqualTo(category.createdAt());
    }

    @Test
    void shouldDeleteCategory() {
        // Arrange
        Category category = categoryRepository.create("Electronics");

        // Act
        boolean result = categoryRepository.delete(category.id());

        // Assert
        assertThat(result).isTrue();
        assertThat(categoryRepository.findById(category.id()))
                .isEmpty();
    }

    @Test
    void shouldReturnEmptyWhenCategoryDoesNotExist() {
        // Arrange
        UUID id = UUID.randomUUID();

        // Act
        Optional<Category> result = categoryRepository.findById(id);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnEmptyWhenUpdatingNonexistentCategory() {
        // Arrange
        UUID id = UUID.randomUUID();

        // Act
        Optional<Category> result =
                categoryRepository.update(id, "Electronics");

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnFalseWhenCategoryDoesNotExist() {
        // Arrange
        UUID id = UUID.randomUUID();

        // Act
        boolean result = categoryRepository.delete(id);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void shouldRejectDuplicateCategoryName() {
        // Arrange
        categoryRepository.create("Electronics");

        // Act and Assert
        assertThatThrownBy(() ->
                categoryRepository.create("Electronics"))
                .isInstanceOf(DuplicateKeyException.class);
    }
}