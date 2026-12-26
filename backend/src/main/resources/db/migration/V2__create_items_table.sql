CREATE TABLE items (
                            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            category_id UUID NOT NULL REFERENCES categories(id) ON DELETE RESTRICT,
                            name VARCHAR(100) NOT NULL,
                            retailer VARCHAR(500),
                            purchase_price DECIMAL(12, 2) CHECK (purchase_price >= 0),
                            purchase_date DATE,
                            notes VARCHAR(1000),
                            created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_items_category_id ON items(category_id);