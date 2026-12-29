-- Vai trò mã DELIVERY hiện dùng cho nhân viên cửa hàng nói chung.
-- Nhân viên giao hàng sẽ là một vai trò riêng, thêm sau.
UPDATE ia_role
SET name = 'Nhân viên', description = 'Branch staff access'
WHERE code = 'DELIVERY';
