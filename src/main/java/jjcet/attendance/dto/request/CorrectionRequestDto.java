package jjcet.attendance.dto.request;

import java.time.LocalDate;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CorrectionRequestDto {
    private String scopeType; // STUDENT, BATCH, DEPARTMENT
    private Long scopeId;
    private LocalDate targetDate;
    private Session session;
    private Status oldStatus;
    private Status newStatus;
    private String reason;
    private Long attendanceRecordId;
    private Status requestedStatus;
}
