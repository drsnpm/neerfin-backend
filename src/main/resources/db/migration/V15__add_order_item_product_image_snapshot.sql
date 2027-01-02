ALTER TABLE order_items
    ADD COLUMN product_image_url VARCHAR(1000);

UPDATE order_items oi
SET product_image_url = (
    SELECT pi.image_url
    FROM product_images pi
    WHERE pi.product_id = oi.product_id
    ORDER BY pi.is_primary DESC, pi.display_order ASC, pi.id ASC
    LIMIT 1
);
