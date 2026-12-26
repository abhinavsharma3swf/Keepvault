package com.keepvault.backend.item;

import com.keepvault.backend.category.Category;
import com.keepvault.backend.category.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@Transactional
class ItemRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:18");

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void createItem() {
        Category category = categoryRepository.create("Electronics");
        UUID categoryId = category.id();
        LocalDate date = LocalDate.of(2026, 12, 24);
        ItemSubmitRecord itemSubmitRecord = new ItemSubmitRecord(categoryId, "Test Submit", "Test Retailer", new BigDecimal("5.0"), date, "notes");
        ItemReceiveRecord itemSubmit = itemRepository.createItem(itemSubmitRecord);
        assertThat(itemSubmit.id()).isNotNull();
        assertThat(itemSubmit.createdAt()).isNotNull();
        assertThat(itemSubmit.categoryId()).isEqualTo(categoryId);
        assertThat(itemSubmit.name()).isEqualTo("Test Submit");
        assertThat(itemSubmit.retailer()).isEqualTo("Test Retailer");
        assertThat(itemSubmit.purchasePrice()).isEqualByComparingTo(new BigDecimal("5.0"));
        assertThat(itemSubmit.purchaseDate()).isEqualTo(date);
        assertThat(itemSubmit.notes()).isEqualTo("notes");
    }

    @Test
    void findAllAllItems() {

        Category category = categoryRepository.create("Electronics");
        UUID categoryId = category.id();

        LocalDate date = LocalDate.of(2026, 12, 24);
        ItemSubmitRecord itemRecord = new ItemSubmitRecord(categoryId, "name", "retailer", new BigDecimal("3.0"), date, "Notes");
        ItemSubmitRecord itemRecord1 = new ItemSubmitRecord(categoryId, "name1", "retailer1", new BigDecimal("4.0"), date, "Notes1");

        itemRepository.createItem(itemRecord);
        itemRepository.createItem(itemRecord1);

        List<ItemReceiveRecord> result = itemRepository.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(ItemReceiveRecord::name)
                .containsExactlyInAnyOrder("name","name1");
    }

    @Test
    void shouldFindItemById() {
        Category category = categoryRepository.create("Electronics");
        UUID categoryId = category.id();
        LocalDate date = LocalDate.of(2026, 12, 24);
        ItemSubmitRecord itemRecord = new ItemSubmitRecord(categoryId, "name", "retailer", new BigDecimal("3.0"), date, "Notes");
        ItemSubmitRecord itemRecord1 = new ItemSubmitRecord(categoryId, "name1", "retailer1", new BigDecimal("4.0"), date, "Notes1");

        ItemReceiveRecord itemReceiveRecord = itemRepository.createItem(itemRecord);
        itemRepository.createItem(itemRecord1);


        Optional<ItemReceiveRecord> itemReceiveRecordResult = itemRepository.findById(itemReceiveRecord.id());

        assertThat(itemReceiveRecordResult).hasValue(itemReceiveRecord);
    }

    @Test
    void shouldFindItemByCategory() {
        Category category = categoryRepository.create("Electronics");
        Category category1 = categoryRepository.create("Cycling");
        UUID categoryId = category.id();
        UUID categoryId1 = category1.id();
        LocalDate date = LocalDate.of(2026, 12, 24);
        ItemSubmitRecord itemRecord = new ItemSubmitRecord(categoryId, "name", "retailer", new BigDecimal("3.0"), date, "Notes");
        ItemSubmitRecord itemRecord1 = new ItemSubmitRecord(categoryId, "name1", "retailer1", new BigDecimal("4.0"), date, "Notes1");
        ItemSubmitRecord itemRecord2 = new ItemSubmitRecord(categoryId1, "Category1 item", "retailer2", new BigDecimal("5.0"), date, "Another category item");
        ItemReceiveRecord createdItem = itemRepository.createItem(itemRecord);
        ItemReceiveRecord createdItem1 = itemRepository.createItem(itemRecord1);
        ItemReceiveRecord createdItem2 = itemRepository.createItem(itemRecord2);

        // Act
        List<ItemReceiveRecord> result = itemRepository.findByCategoryId(categoryId);

        // Assert
        assertThat(result)
                .hasSize(2)
                .containsExactlyInAnyOrder(createdItem, createdItem1)
                .doesNotContain(createdItem2);
    }

    @Test
    void shouldUpdateItem() {
        Category category = categoryRepository.create("Electronics");
        UUID categoryId = category.id();
        LocalDate date = LocalDate.of(2026, 12, 24);
        ItemSubmitRecord itemRecord = new ItemSubmitRecord(categoryId, "name", "retailer", new BigDecimal("3.0"), date, "Notes");
        ItemSubmitRecord updateRecord = new ItemSubmitRecord(categoryId, "UpdateName", "Update retailer", new BigDecimal("4.0"), date, "Update Notes");
        ItemReceiveRecord itemReceiveRecord = itemRepository.createItem(itemRecord);
        // Act
        Optional<ItemReceiveRecord> result = itemRepository.updateItem(itemReceiveRecord.id(), updateRecord);

        // Assert
        assertThat(result).hasValueSatisfying(updatedItem -> {
            assertThat(updatedItem.id()).isEqualTo(itemReceiveRecord.id());
            assertThat(updatedItem.categoryId()).isEqualTo(updateRecord.categoryId());
            assertThat(updatedItem.name()).isEqualTo(updateRecord.name());
            assertThat(updatedItem.retailer()).isEqualTo(updateRecord.retailer());
            assertThat(updatedItem.purchasePrice()).isEqualByComparingTo(updateRecord.purchasePrice());
            assertThat(updatedItem.purchaseDate()).isEqualTo(updateRecord.purchaseDate());
            assertThat(updatedItem.notes()).isEqualTo(updateRecord.notes());
            assertThat(updatedItem.createdAt()).isEqualTo(itemReceiveRecord.createdAt());
        });
    }
}
