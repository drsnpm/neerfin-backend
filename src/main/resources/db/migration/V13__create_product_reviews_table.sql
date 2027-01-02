-- V13: Create product_reviews table (star rating 1-5 and optional text feedback, one review per customer per product)

CREATE TABLE product_reviews (
    id BIGSERIAL PRIMARY KEY,

    product_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,

    rating SMALLINT NOT NULL,
    comment VARCHAR(1000),
    is_verified_purchase BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_product_reviews_product
        FOREIGN KEY (product_id)
            REFERENCES products(id)
            ON DELETE CASCADE,

    CONSTRAINT fk_product_reviews_customer
        FOREIGN KEY (customer_id)
            REFERENCES users(id)
            ON DELETE CASCADE,

    CONSTRAINT ck_product_reviews_rating
        CHECK (rating BETWEEN 1 AND 5),

    CONSTRAINT uk_product_reviews_product_customer
        UNIQUE (product_id, customer_id)
);

CREATE INDEX idx_product_reviews_product_created
    ON product_reviews (product_id, created_at DESC, id DESC);

CREATE INDEX idx_product_reviews_customer_id
    ON product_reviews (customer_id);
