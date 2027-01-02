-- V14: Create wishlist_items table (saved products per customer)

CREATE TABLE wishlist_items (
    id BIGSERIAL PRIMARY KEY,

    customer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_wishlist_items_customer
        FOREIGN KEY (customer_id)
            REFERENCES users(id)
            ON DELETE CASCADE,

    CONSTRAINT fk_wishlist_items_product
        FOREIGN KEY (product_id)
            REFERENCES products(id)
            ON DELETE CASCADE,

    CONSTRAINT uk_wishlist_items_customer_product
        UNIQUE (customer_id, product_id)
);

CREATE INDEX idx_wishlist_items_customer_created
    ON wishlist_items (customer_id, created_at DESC, id DESC);

CREATE INDEX idx_wishlist_items_product_id
    ON wishlist_items (product_id);
