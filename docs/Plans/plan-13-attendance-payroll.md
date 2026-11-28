# Plan 13 — Chấm công và tính lương theo ca cho Pine Drink

## 1. Mục tiêu

Một mô-đun trong trang quản trị Pine Drink nhận dữ liệu giờ vào/ra từ phần mềm chấm công ngoài. Quản lý rà soát từng ca và chốt công theo chi nhánh, sau đó người phụ trách lương lập bảng lương tháng từ kỳ công đã chốt.

Nghiệp vụ tham khảo từ EasyBooks 200/133 là chuỗi **Bảng chấm công theo buổi hoặc theo giờ → Tổng hợp công → Bảng lương**. Pine Drink áp dụng chuỗi này cho nhân viên làm theo ca ở quán đồ uống. Tệp Excel là phương thức trao đổi dữ liệu với phần mềm chấm công ngoài.

### Luồng vận hành của quán

```mermaid
flowchart LR
    source[File chấm công hoặc nhập tay] --> attendance[Bảng chấm công từng ca]
    attendance --> summary[Tổng hợp và chốt công tháng]
    summary --> draft[Sinh bảng lương nháp]
    draft --> confirmed[Xác nhận bảng lương]
    setup[Nhân viên và ca mẫu] --> attendance
    rates[Đơn giá theo tháng hiệu lực] --> draft
```

Quản lý chi nhánh ghi công và chốt kỳ. Người phụ trách lương thiết lập đơn giá, lập bảng nháp, rà phụ cấp và xác nhận. Khi cần giải thích một khoản tiền, người có quyền xem bảng lương có thể đối chiếu số giờ đã dùng với kỳ công nguồn. Quyền xem chi tiết từng ca được kiểm tại màn chấm công.

## 2. Phạm vi bản đầu

| Hạng mục | Phương án đề xuất |
|---|---|
| Kỳ công và kỳ lương | Một kỳ công và tối đa một bảng lương cho mỗi chi nhánh và tháng |
| Đầu vào | Hai mẫu Excel `.xlsx` theo giờ hoặc theo buổi. Quản lý có thể nhập hoặc sửa chi tiết từ ô ngày trên bảng công tương ứng |
| Ca làm | Dùng ca mẫu theo chi nhánh. Một nhân viên có thể làm nhiều ca trong ngày. Bản đầu xử lý ca bắt đầu và kết thúc cùng ngày |
| Công theo giờ | Giờ ra trừ giờ vào và phút nghỉ. Ca mẫu quy định nghỉ mặc định khi nhập tay, dung sai đi trễ/về sớm, ngưỡng và tỷ lệ tăng ca |
| Công theo buổi | Ký hiệu quy định nửa hoặc đủ buổi, có tính là đã làm và tỷ lệ hưởng lương. Giờ chuẩn bằng thời lượng ca mẫu trừ nghỉ mặc định |
| Lương | Một mức lương theo giờ cho mỗi nhân viên ở mỗi chi nhánh trong một tháng, kèm phụ cấp nhập trên bảng lương nháp |
| Dữ liệu demo | Một chi nhánh, ba nhân viên giả lập và một kỳ có dữ liệu theo giờ lẫn ký hiệu theo buổi |

Đồng bộ API, tự bấm vào/ra ca, ca qua đêm, biểu thuế, bảo hiểm, hạch toán và thanh toán là các phần có thể xem xét riêng sau bản demo.

## 3. Các màn hình

Phân hệ **Nhân sự và tiền lương** có mục riêng trong thanh điều hướng quản trị. Các màn hình giữ chi nhánh và kỳ công khi người dùng chuyển trang trong phân hệ. Bộ chọn chi nhánh trên từng màn chỉ liệt kê nơi tài khoản có quyền tương ứng.

| Màn hình | Đường dẫn |
|---|---|
| Bảng chấm công | `/admin/hr/attendance` |
| Tổng hợp công | `/admin/hr/summary` |
| Bảng lương | `/admin/hr/payroll` |
| Thiết lập công và lương | `/admin/hr/settings` |

### Sử dụng trên Pine Drink

1. Khởi động backend để Flyway áp dụng migration `V17` và `V18`. Quyền mặc định là Admin quản lý cả công và lương, Manager quản lý công trong phạm vi được cấp. Đăng nhập lại để giao diện nạp quyền. Nếu máy đã có cache quyền trước migration, quyền mới xuất hiện sau khi cache cũ hết hạn, tối đa 15 phút theo cấu hình hiện tại.
2. Nếu Pine Drink chưa có chi nhánh, bấm **Thêm chi nhánh** ở màn **Bảng chấm công** để mở biểu mẫu tạo chi nhánh. Kiểm tra tài khoản nhân viên đang hoạt động và đã được gán vai trò vận hành tại chi nhánh trong **Tài khoản**. Mở **Nhân sự và tiền lương → Thiết lập công và lương** để nối mã nhân viên, khai báo ca và đơn giá.
3. Chọn chi nhánh và tháng, bấm **Mở kỳ công**, sau đó chọn **Theo giờ** hoặc **Theo buổi**. Bấm ô **+** để ghi công hoặc mở **Nhập Excel → Tải mẫu Excel** cho bảng đang chọn.
4. Mở **Tổng hợp công** để đối chiếu từng nhân viên và chốt công. Qua **Bảng lương**, bấm **Sinh bảng lương**, lưu phụ cấp nếu có rồi xác nhận.

Khi chạy profile `dev`, Flyway nạp hai migration dữ liệu demo trong `db/dev`. Mở **Pine Drink Demo - Chấm công**, kỳ **11/2026**, để thử với 3 nhân viên giả lập, 2 ca mẫu, 7 bản ghi theo giờ và 4 bản ghi theo buổi. Kỳ được tạo ở trạng thái mở. Khi migration chạy lại, dữ liệu đã sửa và trạng thái chốt được giữ. Chi nhánh demo ở trạng thái bảo trì để dùng trong trang quản trị.

| Màn hình | Các thao tác chính |
|---|---|
| **Thiết lập** | Quản lý danh mục và đơn giá theo chi nhánh |
| **Bảng chấm công** | Lọc theo người và ngày. Nhập Excel, xem trước, xác nhận nhập. Xem giờ thực tế từng ca, đánh dấu có làm/vắng, ghi lý do khi sửa giờ |
| **Tổng hợp công** | Xem số ca đã làm, số ca vắng và tổng giờ công từng người. Mở chi tiết về các ca nguồn. Xem lại và chốt công |
| **Bảng lương** | Lập bảng từ kỳ đã chốt, xem giờ công và đơn giá, nhập phụ cấp trên bản nháp, xác nhận bảng lương |

### Nội dung chính trên ba bảng

| Màn hình | Mỗi dòng hiển thị | Thao tác theo trạng thái |
|---|---|---|
| **Bảng chấm công** | Một nhân viên trên mỗi hàng, ngày trong tháng chạy ngang, tổng giờ ở cuối hàng. Bấm ô công để xem các ca, giờ vào/ra, phút nghỉ, trạng thái và nguồn của ngày đó | Kỳ đang mở cho nhập Excel, thêm ca từ ô trống hoặc chỉnh ca từ ô đã có công. Kỳ đã chốt cho tra cứu |
| **Tổng hợp công** | Một nhân viên trong tháng, gồm số ca làm, số ca vắng và tổng giờ công. Bấm vào số giờ để mở các ca đã tính vào tổng | Quản lý rà chi tiết, xác nhận chi nhánh và tháng rồi chốt công. Kỳ đã chốt hiển thị người và thời điểm chốt |
| **Bảng lương** | Một nhân viên trong tháng, gồm giờ công, đơn giá, tiền theo giờ, phụ cấp và tổng tiền. Đầu bảng ghi kỳ công nguồn | **Sinh bảng lương** tạo bản nháp. Trong bản nháp cho sửa phụ cấp. **Xác nhận bảng lương** chuyển sang bản chỉ đọc |

Ở bước xem trước Excel, dòng lỗi hiển thị số dòng và lý do để xử lý đúng chỗ. Ví dụ, bổ sung ánh xạ trong Thiết lập khi gặp mã nhân viên lạ, hoặc xác minh giờ ra còn thiếu với quản lý rồi xem trước lại. Dữ liệu được đưa vào bảng công sau khi xác nhận nhập.

### Tùy chọn và danh mục

Đặt cấu hình tại **Quản trị → Nhân sự và tiền lương → Thiết lập công và lương**. Người dùng chọn chi nhánh trước khi xem hoặc sửa danh mục.

| Mục thiết lập | Dữ liệu cần nhập | Dùng ở đâu |
|---|---|---|
| **Nhân viên và mã chấm công** | Tài khoản Pine Drink, mã nhân viên bên nguồn. Ví dụ `NV001` là An tại chi nhánh A | Ghép dòng Excel với đúng tài khoản trong chi nhánh |
| **Danh mục ca làm** | Mã, tên, giờ mẫu, nghỉ mặc định và dung sai trễ/sớm. Có thể bật tăng ca và đặt ngưỡng vượt chuẩn cùng tỷ lệ trả | Ghép ca khi nhập Excel, gợi ý giờ và phút nghỉ khi nhập tay, tính quy đổi buổi và phút tăng ca |
| **Ký hiệu chấm công theo buổi** | Mã, diễn giải, nửa hoặc đủ buổi, tỷ lệ hưởng lương, có tính là ca làm, đang áp dụng | Dùng trên popup ghi công và khi nhập Excel theo buổi. Mã và số phút đã ghi được lưu cùng ca |
| **Đơn giá theo giờ** | Nhân viên, mức tiền theo giờ và tháng bắt đầu áp dụng | Lấy đơn giá đúng tháng khi lập bảng lương. Chỉ cấp quyền đọc hoặc sửa cho người có quyền lương tương ứng |

Hai bảng dùng chung kỳ công tháng. Cùng một nhân viên, ngày và ca mẫu chỉ được ghi một lần. Các ca chiếm cùng khoảng giờ bị chặn ở cả hai hình thức. Nửa buổi quy đổi nửa thời lượng chuẩn của ca mẫu đã chọn. Cấu hình mới áp dụng khi ghi hoặc sửa ca, còn các bản ghi đã lưu giữ số phút và hệ số của lần ghi trước.

## 4. Tích hợp qua Excel

### Chốt một mẫu nguồn

MISA AMIS Chấm công là ứng viên đã đối chiếu tài liệu. Phần mềm hỗ trợ xuất bảng chấm công chi tiết có giờ vào/ra và cung cấp nhiều mẫu xuất. Mốc đầu tiên là lấy một file xuất có dữ liệu giả lập hoặc đã ẩn thông tin cá nhân, chọn đúng một mẫu và xác nhận cách phân biệt từng nhân viên, ngày và ca. [Hướng dẫn xuất bảng chấm công chi tiết của MISA](https://helpamis.misa.vn/amis-cham-cong/kb/xuat-khau-bang-cham-cong-chi-tiet-voi-day-du-thong-tin-gio-vao-ra-di-muon-ve-som-lam-them-cua-nhan-vien/)

Nút **Tải mẫu Excel** cung cấp tệp `.xlsx` Pine Drink đọc được. Chép từng ca từ file xuất vào mẫu sau khi đối chiếu mã. Bố cục xuất riêng của AMIS cần một file thực tế để xác nhận ánh xạ trực tiếp.

| `employee_code` | `work_date` | `shift_code` | `check_in` | `check_out` | `break_minutes` | `status` | `branch_code` |
|---|---|---|---|---|---|---|---|
| NV001 | 2026-11-05 | TOI | 17:10 | 21:55 | 0 | WORKED | PINE-A |

Mẫu theo buổi dùng các cột `employee_code`, `work_date`, `shift_code`, `symbol_code` và `branch_code` tùy chọn. Ký hiệu lấy từ danh mục tại chi nhánh.

- Mỗi lượt nhập áp dụng cho một chi nhánh và một tháng. Đối chiếu mã nhân viên và mã ca trong chi nhánh đã chọn. Nếu điền `branch_code`, mã phải khớp với mã hiển thị ở màn nhập. Có thể để cột này trống khi đã kiểm tra file thuộc chi nhánh đang chọn.
- Đọc ngày và giờ theo định dạng đã chốt cho mẫu. Đưa dữ liệu về phút công theo ngày làm việc của chi nhánh. Mã nhân viên giữ dạng văn bản để bảo toàn số 0 đầu mã.
- Một dòng tính công tương ứng một ca đã có cặp giờ vào/ra. Mẫu dùng nhiều cột theo ngày cần chuyển về từng ca trước khi kiểm tra. Dòng trống bỏ qua. Ca có một đầu giờ, giờ ra sớm hơn hoặc bằng giờ vào, thời gian nghỉ vượt thời lượng ca hoặc mã chưa ánh xạ đều cần sửa.
- `status` để trống hoặc ghi `WORKED` đối với ca làm. Với ca vắng đã được xác nhận, dùng `ABSENT` và để trống giờ vào/ra, phút nghỉ bằng 0 hoặc bỏ trống. File nhận tối đa 2.000 dòng công và 3 MB.

### Xem trước và ghi dữ liệu

1. Quản lý chọn chi nhánh, tháng và file. Backend trả về số dòng mới, dòng trùng và dòng lỗi hoặc xung đột, kèm số dòng trong file.
2. Khóa nhận diện một dòng là **kỳ công + nhân viên + ngày làm + ca**. Cùng khóa và cùng dữ liệu thì bỏ qua. Cùng khóa nhưng khác giờ, thời gian nghỉ hoặc trạng thái thì báo xung đột. Hai ca cùng người trong cùng ngày bị chồng giờ thì báo lỗi.
3. Khi file hết lỗi, quản lý bấm **Xác nhận nhập**. Backend đọc lại file, kiểm quyền và kiểm trạng thái kỳ tại thời điểm ghi. Các dòng mới được lưu cùng một giao dịch. Nếu kỳ vừa chốt hoặc phát sinh xung đột, trả lại lý do để người dùng rà soát.
4. Mỗi ca lưu nguồn `EXCEL` hoặc `MANUAL`, người ghi và thời điểm. Nếu quản lý sửa ca đã nhập, giữ nguồn ban đầu và ghi người sửa cùng lý do.

Nếu dùng dữ liệu giả lập theo mẫu chuẩn trong demo, trình bày đó là ca kiểm tra luồng nhập Excel. Mốc xác nhận tương thích với phần mềm ngoài là chạy thành công bằng file xuất thật theo mẫu đã chọn.

## 5. Chốt công và tính lương

- **Kỳ công** có hai trạng thái `OPEN` và `CLOSED`. Trong `OPEN`, người có quyền chấm công có thể nhập file, thêm ca và sửa ca. Tổng hợp công tính lại từ các bản ghi đã ghi nhận. Khi chốt, hệ thống lưu người và thời điểm chốt. Các thao tác thêm, sửa và nhập file vào kỳ `CLOSED` bị từ chối.
- **Bảng lương** lập từ kỳ `CLOSED`, một dòng trên mỗi nhân viên xuất hiện trong kỳ. Bản nháp lấy đơn giá có tháng hiệu lực gần nhất tại hoặc trước tháng công. Thiếu đơn giá thì báo nhân viên cần bổ sung trước khi lập. Giờ công, đơn giá và phụ cấp được lưu vào dòng lương để tra lại.
- Trong `DRAFT`, người có quyền lương có thể nhập phụ cấp từng người. Khi `CONFIRMED`, bảng lương thành bản chỉ đọc. Thao tác lập lại trả về bảng hiện có để tránh sinh trùng và giữ phụ cấp đã nhập.
- Phút hưởng lương theo buổi bằng phút chuẩn của ca nhân số buổi và tỷ lệ hưởng. Phút tăng ca theo giờ là phần phút thực làm vượt giờ chuẩn và ngưỡng cấu hình. Bảng lương tách tiền công thường, tiền tăng ca theo hệ số đã lưu và phụ cấp. Hai khoản tiền công được làm tròn `HALF_UP` theo đồng trước khi cộng.

Ví dụ một ca 17:10–21:55 có 285 phút công. Nếu tháng của nhân viên có tổng cộng 3.600 phút, đơn giá 25.000 đồng/giờ và phụ cấp 100.000 đồng thì bảng lương ghi **1.600.000 đồng**.

## 6. Thiết kế kỹ thuật

### Dữ liệu

Dùng ID và trường audit theo convention hiện có. Tạo migration Flyway mới, nối sau `V16` ở checkout hiện tại.

| Bảng đề xuất | Dữ liệu chính và ràng buộc |
|---|---|
| `hr_employee` | `account_id`, `branch_id`, mã nhân viên nguồn. Duy nhất theo cặp tài khoản–chi nhánh và theo cặp mã nguồn–chi nhánh |
| `hr_employee_rate` | Nhân viên, tháng bắt đầu hiệu lực, đơn giá giờ. Mỗi người có tối đa một đơn giá bắt đầu hiệu lực trong cùng tháng |
| `hr_shift` | Chi nhánh, mã/tên ca, mã ca nguồn, giờ mẫu. Mã ca nguồn duy nhất theo chi nhánh |
| `hr_attendance_period` | Chi nhánh, tháng, trạng thái, người và thời điểm chốt. Duy nhất theo chi nhánh–tháng |
| `hr_attendance_entry` | Kỳ công, nhân viên, ca, ngày làm, giờ vào/ra, phút nghỉ, trạng thái, nguồn và lý do sửa. Duy nhất theo kỳ–nhân viên–ngày–ca |
| `hr_payroll` | Kỳ công nguồn, trạng thái, người và thời điểm xác nhận. Duy nhất theo kỳ công |
| `hr_payroll_line` | Nhân viên, phút công, đơn giá, phụ cấp, thành tiền. Duy nhất theo bảng lương–nhân viên |

Tổng hợp công là truy vấn nhóm từ ca trong kỳ. Nhập, sửa công, chốt công và lập lương kiểm trạng thái trong giao dịch sau khi khóa bản ghi kỳ. Sửa phụ cấp và xác nhận lương khóa bản ghi bảng lương để tránh ghi vào bảng vừa xác nhận. Ràng buộc duy nhất bảo vệ kỳ công, ca và bảng lương khi có yêu cầu đồng thời.

### Điểm tích hợp backend và frontend

- **Backend Spring Boot** dùng các tầng controller, service, repository, entity và mapper của Pine Drink. Spring Data JPA truy vấn dữ liệu và khóa kỳ công hoặc bảng lương trong giao dịch. `AccessScopeService` kiểm tra quyền theo chi nhánh. API đặt dưới `/api/v1/attendance-payroll`, trả phản hồi qua `BaseResponse` và xử lý lỗi qua `GlobalExceptionHandler`. Flyway quản lý bảng và quyền.
- **Angular** lazy-load nhóm route `/admin/hr` và đăng ký phân hệ ở `AdminLayoutComponent`. Các màn dùng chung bộ chọn chi nhánh, xác nhận thao tác và thông báo. Liên kết **Xem công** truyền chi nhánh, kỳ và nhân viên sang trang chấm công.
- API nhận giờ vào/ra theo định dạng `HH:mm:ss` của backend Pine Drink. Giao diện và mẫu Excel nhập giờ đến phút.

| Đường dẫn sau `/api/v1/attendance-payroll` | Thao tác |
|---|---|
| GET `/branches`, `/setup`, `/month` | Lấy chi nhánh theo quyền, thiết lập và các bảng trong kỳ |
| PUT `/employees`, `/shifts`, `/symbols`, `/rates` | Lưu ánh xạ nhân viên, cấu hình ca, ký hiệu theo buổi và đơn giá theo tháng hiệu lực |
| POST `/periods`, PUT `/periods/{periodId}/entries` | Mở kỳ công, thêm hoặc chỉnh ca thủ công |
| GET `/import-template`, POST `/periods/{periodId}/imports/{preview,confirm}` | Tải mẫu, xem trước và xác nhận nhập Excel |
| POST `/periods/{periodId}/close`, `/periods/{periodId}/payroll` | Chốt công, sinh bảng lương từ kỳ đã chốt |
| PUT `/payroll/{payrollId}/lines/{lineId}`, POST `/payroll/{payrollId}/confirm` | Lưu phụ cấp và xác nhận bảng lương |

### Quyền và phạm vi chi nhánh

| Quyền | Sử dụng |
|---|---|
| `ATTENDANCE_VIEW` | Xem bảng chấm công và tổng hợp công |
| `ATTENDANCE_MANAGE` | Ánh xạ mã nhân viên, quản lý ca mẫu, nhập file, sửa ca và chốt công |
| `PAYROLL_VIEW` | Xem bảng lương và đơn giá |
| `PAYROLL_MANAGE` | Cấu hình đơn giá, lập bảng lương, nhập phụ cấp và xác nhận |

Áp dụng `PERM_*` ở controller theo convention. Ở service, xác định chi nhánh thật từ kỳ hoặc bảng lương và kiểm tra quyền đó được cấp qua một role assignment đang hiệu lực ở đúng chi nhánh hoặc ở scope `SYSTEM`. `AccessScopeServiceImpl.resolveAccessScope` hiện gom phạm vi từ các assignment, còn `RolePermissionRepository.findActivePermissionCodesByAccountId` gom danh sách quyền từ các role. Mô-đun này cần kiểm quyền và scope trên cùng assignment để người có quyền lương ở A và chỉ có quyền chấm công ở B chỉ mở được lương ở A. Giữ thông tin tiền lương tại API có quyền lương.

## 7. Thứ tự triển khai

| Mốc | Công việc | Kết quả bàn giao |
|---|---|---|
| 1. Mẫu nguồn và dữ liệu demo | Chọn một file xuất Excel, xác nhận các cột và khóa ca. Chuẩn bị hai chi nhánh và nhân viên giả lập | Một mẫu dữ liệu, bảng ánh xạ và file thử cho ca hợp lệ/lỗi |
| 2. Thiết lập và kỳ công | Migration, quyền theo chi nhánh, hồ sơ nhân viên, ca mẫu, tạo kỳ và nhập một ca thủ công | Vào được menu và ghi một ca ở đúng chi nhánh |
| 3. Nhập Excel | Đọc mẫu đã chốt, xem trước, kiểm trùng/xung đột, ghi file và hiển thị lỗi | Nhập file thật của mẫu đã chọn và chạy lại để kiểm chống trùng |
| 4. Tổng hợp và chốt | Tính số ca, giờ công theo nhân viên, xem lại nguồn và chốt kỳ | Có màn tổng hợp khớp với dữ liệu ca và chứng minh kỳ đã chốt được khóa |
| 5. Bảng lương và nghiệm thu | Đơn giá hiệu lực, lập nháp, phụ cấp, xác nhận, đối chiếu kết quả và kiểm quyền | Demo từ file tới bảng lương, bảng kết quả kiểm thử và ảnh cho báo cáo |

Có thể triển khai hồ sơ nhân viên, ca mẫu và kỳ công trong lúc chờ file xuất. Mẫu chuẩn ở mục 4 dùng để kiểm thử nội bộ, còn bước nghiệm thu tương thích đọc file xuất từ phần mềm đã chọn.

## 8. Tiêu chí nghiệm thu

| Ca kiểm thử | Kết quả mong đợi |
|---|---|
| Nhập file đúng của mẫu nguồn đã chọn | Ánh xạ đúng người, chi nhánh, ngày và ca. Tổng phút công khớp với các giờ vào/ra và phút nghỉ |
| Nhập lại cùng file | Không phát sinh thêm ca và tổng giờ giữ nguyên |
| Cùng khóa ca nhưng khác giờ hoặc có hai ca chồng giờ | Báo rõ dòng xung đột. Giao dịch không ghi dữ liệu dở dang |
| Mã lạ, ca thiếu giờ ra, hoặc ngày ngoài kỳ | Báo theo số dòng và cho sửa trước khi xác nhận nhập |
| Hai ca hợp lệ trong ngày và một ca vắng | Tính đủ hai ca, ca vắng bằng 0 phút |
| Nhập hoặc sửa sau khi chốt công | Bị từ chối. Bảng công đã chốt giữ nguyên |
| Hai người nhập và chốt công cùng lúc | Kỳ đã chốt chứa toàn bộ lượt nhập đã hoàn tất trước khi chốt. Lượt nhập đến sau bị từ chối |
| Lập lương trước khi chốt công hoặc khi thiếu đơn giá | Báo điều kiện cần xử lý. Chưa tạo bảng lương |
| Lập lương hai lần với cùng kỳ | Một bảng duy nhất, phụ cấp đã nhập được giữ |
| Tính 3.600 phút, 25.000 đồng/giờ và phụ cấp 100.000 đồng | Bảng lương ra đúng 1.600.000 đồng |
| Thêm mức lương hiệu lực từ tháng sau | Kỳ trước dùng mức cũ. Bảng đã xác nhận xem lại đúng số đã lưu |
| Quản lý có quyền lương ở A và quyền chấm công ở B | Xem được lương A. Mở trực tiếp API lương B bị từ chối |

Chạy kiểm thử mốc theo thứ tự parser, xử lý kỳ công, tính tiền và phân quyền. Sau đó chạy demo trên bản phát triển Pine Drink với dữ liệu giả lập, kèm đối chiếu kết quả từng bước.

## 9. Demo và báo cáo thực tập

**Tên đề tài đề xuất** — *Vận dụng nghiệp vụ chấm công và tính lương của EasyBooks 200/133 vào hệ thống Pine Drink*.

### Kịch bản demo có thể tính tay

Thiết lập nhân viên An ở chi nhánh A, mã nguồn `NV001`, đơn giá **25.000 đồng/giờ** và phụ cấp demo **100.000 đồng**. Dùng một file giả lập theo mẫu chuẩn hoặc tệp xuất thật của phần mềm chấm công với dữ liệu thử.

| Bước | Thao tác khi demo | Kết quả để đối chiếu |
|---|---|---|
| 1 | Xem trước file gồm ca sáng `08:00–12:00` và ca tối vào `17:10`, thiếu giờ ra | Hiện dòng ca tối cần bổ sung và lý do |
| 2 | Xác minh ca tối kết thúc `21:55`, sửa file rồi xác nhận nhập. Nhập lại file một lần | Hai ca hợp lệ. Ca sáng 240 phút, ca tối 285 phút. Lượt nhập lại bỏ qua cả hai ca trùng |
| 3 | Đánh dấu một ca đã phân công nhưng An vắng vào ngày khác. Mở Tổng hợp công và chốt | Hai ca làm, một ca vắng, tổng **525 phút = 8 giờ 45 phút** |
| 4 | Sinh bảng lương, nhập phụ cấp và xác nhận | Tiền công **218.750 đồng**, phụ cấp **100.000 đồng**, tổng **318.750 đồng** |
| 5 | Mở lại bảng công, bảng lương và thử thao tác từ tài khoản chỉ có quyền chấm công | Có thể đối chiếu 525 phút về hai ca nguồn. Tài khoản chấm công chỉ làm việc với dữ liệu công thuộc phạm vi được cấp |

Khi bảo vệ, tập trung vào ba kết quả có thể chứng minh trực tiếp trên màn hình gồm xử lý file lỗi, tính công và lương đúng bằng tính tay, và tra ngược kết quả lương về các ca nguồn.

### Nội dung trình bày

1. Mô tả bài toán của quán và cách dữ liệu chấm công đi từ phần mềm nguồn đến ứng dụng.
2. Đối chiếu ba bước nghiệp vụ tham khảo từ EasyBooks với ba bước tương ứng của Pine Drink. Nêu rõ cách đơn giản hóa theo ca, theo giờ và theo chi nhánh.
3. Dùng sơ đồ luồng ở mục 1. Chụp màn hình xem trước file, kỳ công đã chốt và bảng lương có thể đối chiếu về từng ca.
4. Trình bày kết quả thử đúng, thử lỗi và kiểm tra quyền. Khi đã nghiệm thu bằng file xuất của phần mềm ngoài, ghi phương thức tích hợp đã chạy là nhập Excel. API là hướng đồng bộ tự động khi có quyền kết nối. [Tài liệu API AMIS Chấm công](https://helpamis.misa.vn/amis-cham-cong/wp-content/uploads/2026/10/d67de078-6d2b-4f6c-bad2-bf511491d632.pdf)
