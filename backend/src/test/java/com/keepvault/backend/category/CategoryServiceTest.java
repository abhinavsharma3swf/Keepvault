package com.keepvault.backend.category;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class) /* Initializes Mockito for JUnit */
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks /*Creates the real service and injects the mock repository */
    private CategoryService categoryService;

    @Test
    void shouldCreateCategory() {
        // Arrange
        String submitName = "  Electronics  ";

        Category expectedCategory = new Category(
                UUID.randomUUID(),
                "Electronics",
                OffsetDateTime.now()
        );

        //Stubbing//
        when(categoryRepository.create("Electronics")).thenReturn(expectedCategory);

        // Act
        Category result = categoryService.create(submitName);

        // Assert
        assertThat(result).isEqualTo(expectedCategory);
        verify(categoryRepository).create("Electronics");
    }

    @Test
    void shouldFindAllCategories() {

        //Arrange
       Category category = new Category(UUID.randomUUID(), "Electronics", OffsetDateTime.now());
       Category category1 = new Category(UUID.randomUUID(), "Cycling", OffsetDateTime.now());

       List<Category> expectedCategories = List.of(category, category1);

        //Stubbing
        when(categoryRepository.findAll()).thenReturn(expectedCategories);

        //Act
        List<Category> result = categoryService.findAll();
        assertThat(result).isEqualTo(expectedCategories);
        verify(categoryRepository).findAll();
    }

    @Test
    void shouldFindCategoryById() {
        Category category = new Category(UUID.randomUUID(), "Electronics", OffsetDateTime.now());

        when(categoryRepository.findById(category.id())).thenReturn(Optional.of(category));

        Category result = categoryService.findById(category.id());
        assertThat(result).isEqualTo(category);
        verify(categoryRepository).findById(category.id());
    }

    @Test
    void shouldThrowExceptionWhenCategoryDoesNotExist() {
    UUID id = UUID.randomUUID();
    when(categoryRepository.findById(id)).thenReturn(Optional.empty());
    assertThatThrownBy(() ->  categoryService.findById(id))
            .isInstanceOf(NoSuchElementException.class)
            .hasMessage("Category not found");
    verify(categoryRepository).findById(id);
    }

    @Test
    void shouldUpdateCategory() {
        Category category = new Category(UUID.randomUUID(), "Electronics", OffsetDateTime.now());
        String submitName = "  Cycling Update Category  ";
        String expectedName = "Cycling Update Category";
        Category expectedCategory = new Category(
                category.id(),
                expectedName,
                category.createdAt());

        when(categoryRepository.update(category.id(), expectedName)).thenReturn(Optional.of(expectedCategory));

        Category result = categoryService.update(category.id(), submitName);
        assertThat(result).isEqualTo(expectedCategory);
        verify(categoryRepository).update(category.id(), expectedName);
    }

    @Test
    void shouldThrowExceptionWhenUpdateCategoryDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.update(id, "New Category")).thenReturn(Optional.empty());
        assertThatThrownBy(() ->  categoryService.update(id, "New Category"))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("Category not found to make an update");
        verify(categoryRepository).update(id, "New Category");
    }

    @Test
    void shouldDeleteCategory() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(categoryRepository.delete(id)).thenReturn(true);
        // Act and Assert
        assertThatCode(() -> categoryService.delete(id)).doesNotThrowAnyException();
        verify(categoryRepository).delete(id);
    }

    @Test
    void shouldThrowExceptionWhenDeleteCategoryDoesNotExist() {
        Category category = new Category(UUID.randomUUID(), "Electronics", OffsetDateTime.now());
        when(categoryRepository.delete(category.id())).thenReturn(false);
        assertThatThrownBy(() ->  categoryService.delete(category.id()))
        .isInstanceOf(NoSuchElementException.class)
                .hasMessage("Category not found to delete");
    }
}