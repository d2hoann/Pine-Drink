SET @minio_image_base_url = TRIM(TRAILING '/' FROM
    COALESCE(NULLIF(TRIM('${minioPublicUrl}'), ''), '${minioEndpoint}'));

UPDATE pr_product
SET image_url = CONCAT(@minio_image_base_url, SUBSTRING(image_url, 5))
WHERE image_url LIKE 'null/pine-drink-public/products/%';

UPDATE pr_category
SET image_url = CONCAT(@minio_image_base_url, SUBSTRING(image_url, 5))
WHERE image_url LIKE 'null/pine-drink-public/categories/%';

UPDATE pr_topping
SET image_url = CONCAT(@minio_image_base_url, SUBSTRING(image_url, 5))
WHERE image_url LIKE 'null/pine-drink-public/toppings/%';

UPDATE ia_account
SET avatar_url = CONCAT(@minio_image_base_url, SUBSTRING(avatar_url, 5))
WHERE avatar_url LIKE 'null/pine-drink-public/avatars/%';
