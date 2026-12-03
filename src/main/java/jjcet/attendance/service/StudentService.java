/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.http.HttpStatus
 *  org.springframework.stereotype.Service
 */
package jjcet.attendance.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jjcet.attendance.dto.response.AttendanceResponse;
import jjcet.attendance.dto.response.AttendanceSummary;
import jjcet.attendance.dto.response.SessionAnalyticsResponse;
import jjcet.attendance.dto.response.StudentDashboardDetails;
import jjcet.attendance.entity.Attendance;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Status;
import jjcet.attendance.entity.Student;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.AttendanceRepository;
import jjcet.attendance.repository.StudentRepository;
import jjcet.attendance.repository.UserRepository;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(StudentService.class);
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;

    public Student getCurrentStudent() {
        throw new CustomException("Student portal disabled", HttpStatus.FORBIDDEN);
    }

    public StudentDashboardDetails getStudentDashboardDetails(LocalDate date, Session session, Integer month, Integer year) {
        log.info("Fetching student dashboard details - date: {}, session: {}, month: {}, year: {}", new Object[]{date, session, month, year});
        Student student = this.getCurrentStudent();
        long present = this.attendanceRepository.countByStudentAndStatus(student, Status.P) + this.attendanceRepository.countByStudentAndStatus(student, Status.OD);
        long absent = this.attendanceRepository.countByStudentAndStatus(student, Status.A);
        long leave = this.attendanceRepository.countByStudentAndStatus(student, Status.A);
        long total = present + absent + leave;
        double currentPct = total == 0L ? 0.0 : (double)Math.round((double)present / (double)total * 10000.0) / 100.0;
        double requiredPct = 75.0;
        double shortagePct = currentPct < requiredPct ? (double)Math.round((requiredPct - currentPct) * 100.0) / 100.0 : 0.0;
        List<Object[]> sessionRows = this.attendanceRepository.countBySessionAndStatusForStudent(student);
        Map<Session, Map<Status, Long>> sessionStats = new HashMap<>();
        for (Object[] objectArray : sessionRows) {
            Session ses = (Session) objectArray[0];
            Status s = (Status) objectArray[1];
            Long count = (Long) objectArray[2];
            sessionStats.computeIfAbsent(ses, k -> new HashMap<>()).put(s, count);
        }
        ArrayList<SessionAnalyticsResponse> sessionBreakdown = new ArrayList<SessionAnalyticsResponse>();
        for (Session ses : Session.values()) {
            Map<Status, Long> counts = sessionStats.getOrDefault(ses, Collections.emptyMap());
            long sp = counts.getOrDefault(Status.P, 0L) + counts.getOrDefault(Status.OD, 0L);
            long sa = counts.getOrDefault(Status.A, 0L);
            long sl = counts.getOrDefault(Status.A, 0L);
            long st = sp + sa + sl;
            sessionBreakdown.add(SessionAnalyticsResponse.builder().sessionName(ses.name()).presentCount(sp).absentCount(sa).leaveCount(sl).attendancePercentage(st == 0L ? 0.0 : (double)Math.round((double)sp / (double)st * 10000.0) / 100.0).build());
        }
        List<Attendance> list = this.attendanceRepository.findFilteredAttendance(student, date, session, month, year);
        List<AttendanceResponse> history = list.stream().map(this::mapToResponse).toList();
        return StudentDashboardDetails.builder().currentPercentage(currentPct).requiredPercentage(requiredPct).shortagePercentage(shortagePct).presentCount(present).absentCount(absent).leaveCount(leave).totalCount(total).sessionBreakdown(sessionBreakdown).history(history).build();
    }

    public AttendanceSummary getCurrentStudentSummary() {
        Student student = this.getCurrentStudent();
        long present = this.attendanceRepository.countByStudentAndStatus(student, Status.P) + this.attendanceRepository.countByStudentAndStatus(student, Status.OD);
        long absent = this.attendanceRepository.countByStudentAndStatus(student, Status.A);
        long leave = this.attendanceRepository.countByStudentAndStatus(student, Status.A);
        return AttendanceSummary.of(present, absent, leave);
    }

    private AttendanceResponse mapToResponse(Attendance attendance) {
        Student student = attendance.getStudent();
        Teacher teacher = attendance.getMarkedBy();
        return AttendanceResponse.builder().studentId(student.getId()).registerNumber(student.getRegisterNumber()).studentName(student.getStudentName()).date(attendance.getDate()).session(attendance.getSession()).status(attendance.getStatus()).markedBy(teacher != null ? teacher.getUser().getFullName() : "System").message(String.valueOf((Object)attendance.getStatus()) + " marked for " + String.valueOf((Object)attendance.getSession())).build();
    }

    @Generated
    public StudentService(StudentRepository studentRepository, UserRepository userRepository, AttendanceRepository attendanceRepository) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.attendanceRepository = attendanceRepository;
    }
}
