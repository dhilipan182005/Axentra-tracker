package jjcet.attendance.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnmarkedStudentDto {
    private Long id;
    private String registerNo;
    private String name;
    private String section;
    private Long sectionId;
    private Long departmentId;
    private String departmentName;
}
