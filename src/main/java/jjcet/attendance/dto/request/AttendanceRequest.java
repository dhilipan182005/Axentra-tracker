package jjcet.attendance.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceRequest {
    @NotNull(message="Student ID is required")
    @Positive(message="Invalid student ID")
    private Long studentId;

    @NotNull(message="Session is required")
    private Session session;

    private Status status; // Nullable to allow unmarking (Section 4.2)

    private LocalDate date;
}
