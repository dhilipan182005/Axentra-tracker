package jjcet.attendance.dto.response;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecentActivityResponse {
    private LocalDate date;
    private String batchName;
    private String session;
    private Long presentCount;
    private Long absentCount;
    private String markedBy;
}
