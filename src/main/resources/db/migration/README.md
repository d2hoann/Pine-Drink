# Migration Pine Drink

Flyway khởi tạo database mới bằng bốn file theo thứ tự sau.

1. `B20__pine_drink_schema_and_seed.sql` tạo schema và dữ liệu khởi tạo đến V20.
2. `V21__create_sales_detail_report.sql` tạo báo cáo chi tiết bán hàng.
3. `V22__create_sales_reconciliation.sql` tạo đối soát bán hàng.
4. `V23__create_payroll_payments.sql` tạo bảng lưu thanh toán lương.

Flyway quét cả thư mục `legacy/`. Các file V1–V20 ở đó giúp xác thực checksum và nâng cấp những database đã chạy migration từ trước. Giữ nguyên nội dung các file đã phát hành. Thêm thay đổi tiếp theo bằng file `V24__<mo_ta>.sql`.

Profile `dev` chạy thêm các file dữ liệu mẫu trong `db/dev`. Sau khi chuyển vị trí các migration, dùng một bản build mới cho lần chạy backend tiếp theo để thư mục biên dịch chỉ chứa một bản của mỗi file.
