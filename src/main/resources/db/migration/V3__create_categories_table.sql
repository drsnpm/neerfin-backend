
CREATE TABLE categories (
                            id BIGSERIAL PRIMARY KEY,

                            name VARCHAR(100) NOT NULL,

                            is_active BOOLEAN NOT NULL DEFAULT TRUE,

                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Category names must be unique,
-- regardless of uppercase/lowercase differences.
CREATE UNIQUE INDEX uk_categories_name_lower
    ON categories (LOWER(name));

CREATE INDEX idx_categories_is_active
    ON categories(is_active);
