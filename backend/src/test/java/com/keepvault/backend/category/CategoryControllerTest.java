package com.keepvault.backend.category;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class) /*Loads the web layer without starting the entire application */
class CategoryControllerTest {

    @Autowired /* Injects the configured MockMvc instance */
    private MockMvc mockMvc;

    @MockitoBean /* Registers a mock service in the Spring application context */
    private CategoryService categoryService;

    @Test
    void shouldGetAllCategories() throws Exception {
        // Arrange
        Category category = new Category(UUID.randomUUID(), "Electronics", OffsetDateTime.now());

        when(categoryService.findAll()).thenReturn(List.of(category));

        // Act and Assert
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(category.id().toString()))
                .andExpect(jsonPath("$[0].name").value(category.name()));

        verify(categoryService).findAll();
    }

    @Test
    void shouldGetCategoryById() throws Exception {
        Category category = new Category(UUID.randomUUID(), "Electronics", OffsetDateTime.now());

        when(categoryService.findById(category.id())).thenReturn(category);
        mockMvc.perform(get("/api/categories/" + category.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(category.id().toString()))
                .andExpect(jsonPath("$.name").value(category.name()));
        verify(categoryService).findById(category.id());
    }

    @Test
    void shouldCreateCategory() throws Exception {
        Category category = new Category(UUID.randomUUID(), "Electronics", OffsetDateTime.now());
        when(categoryService.create(category.name())).thenReturn(category);

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                "name": "Electronics"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(category.name()));
    }

    @Test
    void shouldReturnNotFoundWhenCategoryDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();
        when(categoryService.findById(id)).thenThrow(new NoSuchElementException("Category not found"));
        mockMvc.perform(get("/api/categories/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Category not found"));
        verify(categoryService).findById(id);
    }

    @Test
    void shouldReturnBadRequestWhenNameIsBlank() throws Exception {
        // Act and Assert
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "   "
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(categoryService);
    }

    @Test
    void shouldReturnConflictWhenCategoryAlreadyExists() throws Exception {

        // Arrange
        String submitName = "Electronics";

        when(categoryService.create(submitName)).thenThrow(new DuplicateKeyException("Duplicate category"));

        // Act and Assert
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Electronics"
                            }
                            """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail")
                        .value("A record with this value already exists"));

        verify(categoryService).create(submitName);
    }

    @Test
    void shouldUpdateCategory() throws Exception {
        Category category = new Category(UUID.randomUUID(), "Electronics", OffsetDateTime.now());
        when(categoryService.update(category.id(), category.name())).thenReturn(category);

        mockMvc.perform(put("/api/categories/" + category.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                        "name": "Update Category"
                        }
                        """))
                .andExpect(status().isOk());
    }

    @Test
    void shouldDeleteCategory() throws Exception {
        Category category = new Category(UUID.randomUUID(), "Electronics", OffsetDateTime.now());
        doNothing().when(categoryService).delete(category.id());
        mockMvc.perform(delete("/api/categories/" + category.id()))
                .andExpect(status().isNoContent());
        verify(categoryService).delete(category.id());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingNonexistentCategory() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        doThrow(new NoSuchElementException("Category not found"))
                .when(categoryService)
                .delete(id);
        // Act and Assert
        mockMvc.perform(delete("/api/categories/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Category not found"));
        // Verify
        verify(categoryService).delete(id);
    }
}