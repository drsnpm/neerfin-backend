-- V9: Create customer carts and cart_items tables

CREATE TABLE carts (
    id BIGSERIAL PRIMARY KEY,

    customer_id BIGINT NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_carts_customer
        FOREIGN KEY (customer_id)
            REFERENCES users(id)
            ON DELETE CASCADE,

    CONSTRAINT uk_carts_customer_id
        UNIQUE (customer_id)
);

CREATE TABLE cart_items (
    id BIGSERIAL PRIMARY KEY,

    cart_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    cutting_option_id BIGINT,

    quantity BIGINT NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_cart_items_cart
        FOREIGN KEY (cart_id)
            REFERENCES carts(id)
            ON DELETE CASCADE,

    CONSTRAINT fk_cart_items_product
        FOREIGN KEY (product_id)
            REFERENCES products(id),

    CONSTRAINT fk_cart_items_cutting_option
        FOREIGN KEY (cutting_option_id)
            REFERENCES product_cutting_options(id),

    CONSTRAINT chk_cart_items_quantity
        CHECK (quantity > 0),

    CONSTRAINT uk_cart_items_product_cutting
        UNIQUE (cart_id, product_id, cutting_option_id)
);

CREATE UNIQUE INDEX uk_cart_items_product_no_cutting
    ON cart_items (cart_id, product_id)
    WHERE cutting_option_id IS NULL;

CREATE INDEX idx_cart_items_cart_id
    ON cart_items(cart_id);

CREATE INDEX idx_cart_items_product_id
    ON cart_items(product_id);
