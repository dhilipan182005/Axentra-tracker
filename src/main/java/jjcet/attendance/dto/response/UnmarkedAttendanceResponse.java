package jjcet.attendance.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnmarkedAttendanceResponse {
    private List<UnmarkedStudentDto> students;
    private long unmarkedCount;
    private long totalStudents;
    private int page;
    private int size;
    private int totalPages;
    private String message;
}
