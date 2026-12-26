package com.keepvault.backend.item;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ItemRepository {

    private final JdbcClient jdbcClient;

    public ItemRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public ItemReceiveRecord createItem(ItemSubmitRecord itemSubmitRecord) {
        return jdbcClient.sql("""
            INSERT INTO items (
                category_id, name, retailer,
                purchase_price, purchase_date, notes
            )
            VALUES (
                :categoryId, :name, :retailer,
                :purchasePrice, :purchaseDate, :notes
            )
            RETURNING id, category_id, name, retailer,
                purchase_price, purchase_date, notes, created_at
            """)
                .paramSource(itemSubmitRecord) /* Param source can bind the entire java object. use Param just for one column */
                .query(ItemReceiveRecord.class)
                .single();
    }

    public List<ItemReceiveRecord> findAll() {
        return jdbcClient.sql("""
                SELECT id, category_id, name, retailer, purchase_price, purchase_date, notes, created_at
                FROM items
                ORDER BY name
                """)
                .query(ItemReceiveRecord.class)
                .list();
    }

    public Optional<ItemReceiveRecord> findById(UUID id) {
        return jdbcClient.sql("""
                SELECT id, items.category_id, name, items.retailer, items.purchase_price, items.purchase_date, notes, items.created_at
                FROM items
                where id = :id
                """)
                .param("id", id)
                .query(ItemReceiveRecord.class)
                .optional();
    }

    public List<ItemReceiveRecord> findByCategoryId(UUID categoryId) {
        return jdbcClient.sql("""
                 SELECT id, items.category_id, name, items.retailer, items.purchase_price, items.purchase_date, notes, items.created_at
                FROM items
                where category_id = :categoryId
                """)
                .param("categoryId", categoryId)
                .query(ItemReceiveRecord.class)
                .list();
    }

    public Optional<ItemReceiveRecord> updateItem(UUID id, ItemSubmitRecord updateRecord) {
        /*MapSqlParameterSource allows us to construct a single parameter source containing different values
         since we can't use Param Source and Param together we use this to combine them */

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("categoryId", updateRecord.categoryId())
                .addValue("name", updateRecord.name())
                .addValue("retailer", updateRecord.retailer())
                .addValue("purchasePrice", updateRecord.purchasePrice())
                .addValue("purchaseDate", updateRecord.purchaseDate())
                .addValue("notes", updateRecord.notes());

        return jdbcClient.sql("""
            UPDATE items
            SET category_id = :categoryId,
                name = :name,
                retailer = :retailer,
                purchase_price = :purchasePrice,
                purchase_date = :purchaseDate,
                notes = :notes
            WHERE id = :id
            RETURNING id, category_id, name, retailer,
                purchase_price, purchase_date, notes, created_at
            """)
                .paramSource(params)
                .query(ItemReceiveRecord.class)
                .optional();
    }
}
