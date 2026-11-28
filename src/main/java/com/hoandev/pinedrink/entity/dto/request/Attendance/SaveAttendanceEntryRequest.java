package com.hoandev.pinedrink.entity.dto.request.Attendance;

import com.hoandev.pinedrink.entity.enums.AttendanceEntryStatus;
import com.hoandev.pinedrink.entity.enums.AttendanceMode;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

/** Dữ liệu yêu cầu lưu dòng chấm công của nhân viên theo ngày và ca. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaveAttendanceEntryRequest {
    @Size(max = 36)
    private String id;

    @NotBlank
    @Size(max = 36)
    private String employeeId;

    @NotBlank
    @Size(max = 36)
    private String shiftId;

    @NotNull
    private LocalDate workDate;

    private LocalTime inTime;

    private LocalTime outTime;

    @Min(0)
    @Max(1439)
    private int breakMinutes;

    @NotNull
    private AttendanceEntryStatus status = AttendanceEntryStatus.WORKED;

    @Size(max = 255)
    private String reason;

    @NotNull
    private AttendanceMode mode = AttendanceMode.HOUR;

    @Size(max = 20)
    private String symbolCode;

    @Min(0)
    @Max(1439)
    private Integer sessionOvertimeMinutes;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param id định danh Save dòng chấm công của nhân viên theo ngày và ca
     * @param employeeId định danh nhân viên
     * @param shiftId định danh ca làm việc
     * @param workDate ngày làm việc
     * @param inTime giờ vào giờ
     * @param outTime giờ ra giờ
     * @param breakMinutes số phút nghỉ giữa ca
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param reason lý do
     * @param mode chế độ chấm công theo giờ hoặc theo buổi
     * @param symbolCode mã ký hiệu công
     */
    public SaveAttendanceEntryRequest(String id, String employeeId, String shiftId, LocalDate workDate, LocalTime inTime,
                                      LocalTime outTime, int breakMinutes, AttendanceEntryStatus status, String reason,
                                      AttendanceMode mode, String symbolCode) {
        this(id, employeeId, shiftId, workDate, inTime, outTime, breakMinutes, status, reason, mode, symbolCode, null);
    }

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param id định danh Save dòng chấm công của nhân viên theo ngày và ca
     * @param employeeId định danh nhân viên
     * @param shiftId định danh ca làm việc
     * @param workDate ngày làm việc
     * @param inTime giờ vào giờ
     * @param outTime giờ ra giờ
     * @param breakMinutes số phút nghỉ giữa ca
     * @param status mã trạng thái cần lọc hoặc áp dụng
     * @param reason lý do
     */
    public SaveAttendanceEntryRequest(String id, String employeeId, String shiftId, LocalDate workDate, LocalTime inTime,
                                      LocalTime outTime, int breakMinutes, AttendanceEntryStatus status, String reason) {
        this(id, employeeId, shiftId, workDate, inTime, outTime, breakMinutes, status, reason, AttendanceMode.HOUR, null);
    }
}
