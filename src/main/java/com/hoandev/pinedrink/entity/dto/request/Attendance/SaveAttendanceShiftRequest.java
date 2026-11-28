package com.hoandev.pinedrink.entity.dto.request.Attendance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

/** Dữ liệu yêu cầu lưu ca làm việc. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaveAttendanceShiftRequest {
    @Size(max = 36)
    private String id;

    @NotBlank
    @Size(max = 36)
    private String branchId;

    @NotBlank
    @Size(max = 50)
    private String code;

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    @Size(max = 50)
    private String externalCode;

    @NotNull
    private LocalTime startTime;

    @NotNull
    private LocalTime endTime;

    @Min(0)
    @Max(1439)
    private int standardBreakMinutes;

    @Min(0)
    @Max(120)
    private int graceMinutes;

    @Min(0)
    @Max(480)
    private Integer overtimeThresholdMinutes;

    @Min(100)
    @Max(500)
    private int overtimePercent = 150;

    /**
     * Khởi tạo đối tượng với các giá trị được cung cấp.
     *
     * @param id định danh Save ca làm việc
     * @param branchId định danh chi nhánh
     * @param code mã
     * @param name tên
     * @param externalCode mã chấm công bên nguồn
     * @param startTime giờ bắt đầu
     * @param endTime giờ kết thúc
     */
    public SaveAttendanceShiftRequest(String id, String branchId, String code, String name, String externalCode,
                                      LocalTime startTime, LocalTime endTime) {
        this(id, branchId, code, name, externalCode, startTime, endTime, 0, 0, null, 150);
    }
}
