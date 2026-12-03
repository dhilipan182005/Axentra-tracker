/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.domain.Page
 *  org.springframework.data.domain.Pageable
 *  org.springframework.data.jpa.repository.EntityGraph
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.data.jpa.repository.JpaSpecificationExecutor
 *  org.springframework.data.jpa.repository.Query
 *  org.springframework.data.repository.query.Param
 *  org.springframework.stereotype.Repository
 */
package jjcet.attendance.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import jjcet.attendance.entity.Attendance;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Status;
import jjcet.attendance.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AttendanceRepository
extends JpaRepository<Attendance, Long>,
JpaSpecificationExecutor<Attendance> {
    public Page<Attendance> findByStudentOrderByDateDesc(Student var1, Pageable var2);

    public boolean existsByDepartmentId(Long var1);

    public Page<Attendance> findByDate(LocalDate var1, Pageable var2);

    public Optional<Attendance> findByStudentAndDateAndSession(Student var1, LocalDate var2, Session var3);

    public long countByStudentAndStatus(Student var1, Status var2);

    public long countByStudent(Student var1);

    public long countByStudentAndDateBetween(Student var1, LocalDate var2, LocalDate var3);

    public long countByStudentAndStatusAndDateBetween(Student var1, Status var2, LocalDate var3, LocalDate var4);

    public long countByDate(LocalDate var1);

    public long countByDateAndStatus(LocalDate var1, Status var2);

    @Query(value="SELECT a.status, COUNT(DISTINCT a.student) FROM Attendance a WHERE a.date = :date AND (:session IS NULL OR a.session = :session) AND (:academicYear IS NULL OR a.student.academicYear = :academicYear) AND (:departmentId IS NULL OR COALESCE(a.department.id, a.student.department.id) = :departmentId) AND (:batchId IS NULL OR EXISTS (SELECT 1 FROM StudentBatch sb WHERE sb.student = a.student AND sb.batch.id = :batchId)) GROUP BY a.status")
    public List<Object[]> countByStatusForDate(@Param(value="date") LocalDate var1, @Param(value="academicYear") Integer var2, @Param(value="departmentId") Long var3, @Param(value="batchId") Long var4, @Param(value="session") Session var5);

    @Query(value="SELECT a.status, COUNT(DISTINCT a.student) FROM Attendance a WHERE a.date BETWEEN :startDate AND :endDate AND (:session IS NULL OR a.session = :session) AND (:academicYear IS NULL OR a.student.academicYear = :academicYear) AND (:departmentId IS NULL OR COALESCE(a.department.id, a.student.department.id) = :departmentId) AND (:batchId IS NULL OR EXISTS (SELECT 1 FROM StudentBatch sb WHERE sb.student = a.student AND sb.batch.id = :batchId)) GROUP BY a.status")
    public List<Object[]> countByStatusForDateRange(@Param(value="startDate") LocalDate var1, @Param(value="endDate") LocalDate var2, @Param(value="academicYear") Integer var3, @Param(value="departmentId") Long var4, @Param(value="batchId") Long var5, @Param(value="session") Session var6);

    @Query(value="SELECT COALESCE(a.department.id, s.department.id), a.status, COUNT(DISTINCT a.student) FROM Attendance a JOIN a.student s WHERE a.date BETWEEN :startDate AND :endDate AND s.active = true AND (:session IS NULL OR a.session = :session) AND (:academicYear IS NULL OR s.academicYear = :academicYear) AND (:batchId IS NULL OR EXISTS (SELECT 1 FROM StudentBatch sb WHERE sb.student = s AND sb.batch.id = :batchId)) GROUP BY COALESCE(a.department.id, s.department.id), a.status")
    public List<Object[]> countByDepartmentAndStatusForDateRange(@Param(value="startDate") LocalDate var1, @Param(value="endDate") LocalDate var2, @Param(value="academicYear") Integer var3, @Param(value="batchId") Long var4, @Param(value="session") Session var5);

    @Query(value="SELECT sb.batch.id, a.status, COUNT(DISTINCT a.student) FROM Attendance a JOIN a.student s JOIN StudentBatch sb ON sb.student = s WHERE a.date BETWEEN :startDate AND :endDate AND s.active = true AND (:session IS NULL OR a.session = :session) AND (:academicYear IS NULL OR s.academicYear = :academicYear) AND (:departmentId IS NULL OR COALESCE(a.department.id, s.department.id) = :departmentId) GROUP BY sb.batch.id, a.status")
    public List<Object[]> countByBatchAndStatusForDateRange(@Param(value="startDate") LocalDate var1, @Param(value="endDate") LocalDate var2, @Param(value="academicYear") Integer var3, @Param(value="departmentId") Long var4, @Param(value="session") Session var5);

    @Query(value="SELECT a.session, a.status, COUNT(DISTINCT a.student) FROM Attendance a WHERE a.date BETWEEN :startDate AND :endDate AND (:session IS NULL OR a.session = :session) AND (:academicYear IS NULL OR a.student.academicYear = :academicYear) AND (:departmentId IS NULL OR COALESCE(a.department.id, a.student.department.id) = :departmentId) AND (:batchId IS NULL OR EXISTS (SELECT 1 FROM StudentBatch sb WHERE sb.student = a.student AND sb.batch.id = :batchId)) GROUP BY a.session, a.status")
    public List<Object[]> countBySessionAndStatusForDateRange(@Param(value="startDate") LocalDate var1, @Param(value="endDate") LocalDate var2, @Param(value="academicYear") Integer var3, @Param(value="departmentId") Long var4, @Param(value="batchId") Long var5, @Param(value="session") Session var6);

    @Query(value="SELECT a.session, a.status, COUNT(DISTINCT a.student) FROM Attendance a WHERE a.student = :student GROUP BY a.session, a.status")
    public List<Object[]> countBySessionAndStatusForStudent(@Param(value="student") Student var1);

    @Query(value="SELECT a.date, a.status, COUNT(DISTINCT a.student) FROM Attendance a WHERE a.date BETWEEN :startDate AND :endDate AND (:session IS NULL OR a.session = :session) AND (:academicYear IS NULL OR a.student.academicYear = :academicYear) AND (:departmentId IS NULL OR COALESCE(a.department.id, a.student.department.id) = :departmentId) AND (:batchId IS NULL OR EXISTS (SELECT 1 FROM StudentBatch sb WHERE sb.student = a.student AND sb.batch.id = :batchId)) GROUP BY a.date, a.status")
    public List<Object[]> countByDateAndStatusForDateRange(@Param(value="startDate") LocalDate var1, @Param(value="endDate") LocalDate var2, @Param(value="academicYear") Integer var3, @Param(value="departmentId") Long var4, @Param(value="batchId") Long var5, @Param(value="session") Session var6);

    @Query(value="SELECT a.status, COUNT(DISTINCT a.student) FROM Attendance a WHERE (:session IS NULL OR a.session = :session) AND (:academicYear IS NULL OR a.student.academicYear = :academicYear) AND (:departmentId IS NULL OR COALESCE(a.department.id, a.student.department.id) = :departmentId) AND (:batchId IS NULL OR EXISTS (SELECT 1 FROM StudentBatch sb WHERE sb.student = a.student AND sb.batch.id = :batchId)) GROUP BY a.status")
    public List<Object[]> countAllByStatus(@Param(value="academicYear") Integer var1, @Param(value="departmentId") Long var2, @Param(value="batchId") Long var3, @Param(value="session") Session var4);

    @EntityGraph(attributePaths={"student", "student.department", "markedBy"})
    @Query(value="SELECT a FROM Attendance a WHERE a.student = :student AND (:date IS NULL OR a.date = :date) AND (:session IS NULL OR a.session = :session) AND (:month IS NULL OR EXTRACT(MONTH FROM a.date) = :month) AND (:academicYear IS NULL OR EXTRACT(YEAR FROM a.date) = :academicYear) ORDER BY a.date DESC, a.session ASC")
    public List<Attendance> findFilteredAttendance(@Param(value="student") Student var1, @Param(value="date") LocalDate var2, @Param(value="session") Session var3, @Param(value="month") Integer var4, @Param(value="academicYear") Integer var5);

    @EntityGraph(attributePaths={"student", "student.department", "markedBy"})
    @Query(value="SELECT a FROM Attendance a WHERE (:date IS NULL OR a.date = :date) AND (:session IS NULL OR a.session = :session) AND (:departmentId IS NULL OR COALESCE(a.department.id, a.student.department.id) = :departmentId) AND (:academicYear IS NULL OR a.student.academicYear = :academicYear) ORDER BY a.student.registerNumber ASC, a.session ASC")
    public List<Attendance> findDailyReportData(@Param(value="date") LocalDate var1, @Param(value="session") Session var2, @Param(value="departmentId") Long var3, @Param(value="academicYear") Integer var4);

    @EntityGraph(attributePaths={"student", "student.department", "markedBy"})
    @Query(value="SELECT a FROM Attendance a JOIN a.student s WHERE a.date = :date AND (:session IS NULL OR a.session = :session) AND COALESCE(a.sectionSnapshot.id, s.section.id) IN :sectionIds AND (:academicYear IS NULL OR s.academicYear = :academicYear)")
    public List<Attendance> findDailyReportDataForSections(@Param(value="date") LocalDate var1, @Param(value="session") Session var2, @Param(value="sectionIds") Collection<Long> var3, @Param(value="academicYear") Integer var4);

    @EntityGraph(attributePaths={"student", "student.department", "markedBy"})
    @Query(value="SELECT a FROM Attendance a WHERE EXTRACT(MONTH FROM a.date) = :month AND EXTRACT(YEAR FROM a.date) = :calendarYear AND (:departmentId IS NULL OR COALESCE(a.department.id, a.student.department.id) = :departmentId) AND (:academicYear IS NULL OR a.student.academicYear = :academicYear) ORDER BY a.student.registerNumber ASC, a.date ASC")
    public List<Attendance> findMonthlyReportData(@Param(value="month") Integer var1, @Param(value="calendarYear") Integer var2, @Param(value="departmentId") Long var3, @Param(value="academicYear") Integer var4);

    @Query(value="SELECT a.date, a.session, COALESCE(s.sectionName, d.name, 'General'), " +
                 "SUM(CASE WHEN a.status = jjcet.attendance.entity.Status.P OR a.status = jjcet.attendance.entity.Status.OD THEN 1L ELSE 0L END), " +
                 "SUM(CASE WHEN a.status = jjcet.attendance.entity.Status.A THEN 1L ELSE 0L END), " +
                 "COALESCE(u.fullName, t.fullName, t.employeeId, 'Faculty') " +
                 "FROM Attendance a " +
                 "LEFT JOIN a.sectionSnapshot s " +
                 "LEFT JOIN a.department d " +
                 "LEFT JOIN a.markedBy t " +
                 "LEFT JOIN t.user u " +
                 "GROUP BY a.date, a.session, COALESCE(s.sectionName, d.name, 'General'), COALESCE(u.fullName, t.fullName, t.employeeId, 'Faculty') " +
                 "ORDER BY a.date DESC")
    public List<Object[]> findRecentAttendanceActivity(Pageable pageable);

    @EntityGraph(attributePaths={"student", "student.department", "markedBy"})
    public List<Attendance> findByDateAndSessionAndStudentIdIn(LocalDate date, Session session, Collection<Long> studentIds);
}

