SET @minio_image_base_url = TRIM(TRAILING '/' FROM
    COALESCE(NULLIF(TRIM('${minioPublicUrl}'), ''), '${minioEndpoint}'));

UPDATE pr_product
SET image_url = CONCAT(@minio_image_base_url, SUBSTRING(image_url, LOCATE('/', image_url, 8)))
WHERE image_url REGEXP '^http://(localhost|127[.]0[.]0[.]1):9000/pine-drink-public/products/';

UPDATE pr_category
SET image_url = CONCAT(@minio_image_base_url, SUBSTRING(image_url, LOCATE('/', image_url, 8)))
WHERE image_url REGEXP '^http://(localhost|127[.]0[.]0[.]1):9000/pine-drink-public/categories/';

UPDATE pr_topping
SET image_url = CONCAT(@minio_image_base_url, SUBSTRING(image_url, LOCATE('/', image_url, 8)))
WHERE image_url REGEXP '^http://(localhost|127[.]0[.]0[.]1):9000/pine-drink-public/toppings/';

UPDATE ia_account
SET avatar_url = CONCAT(@minio_image_base_url, SUBSTRING(avatar_url, LOCATE('/', avatar_url, 8)))
WHERE avatar_url REGEXP '^http://(localhost|127[.]0[.]0[.]1):9000/pine-drink-public/avatars/';
