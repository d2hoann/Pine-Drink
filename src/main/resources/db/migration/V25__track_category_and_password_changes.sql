-- Đánh dấu sản phẩm bị tắt theo danh mục, để khi bật lại danh mục chỉ bật đúng các sản phẩm đó.
ALTER TABLE pr_product ADD COLUMN disabled_by_category BOOLEAN NOT NULL DEFAULT FALSE;

-- Token đăng nhập phát hành trước thời điểm này không còn hiệu lực.
ALTER TABLE ia_account ADD COLUMN password_changed_at DATETIME NULL;
