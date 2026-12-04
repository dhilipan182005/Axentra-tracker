package jjcet.attendance.config;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import jjcet.attendance.entity.Attendance;
import jjcet.attendance.entity.Batch;
import jjcet.attendance.entity.BatchDepartment;
import jjcet.attendance.entity.Department;
import jjcet.attendance.entity.Organization;
import jjcet.attendance.entity.Section;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Status;
import jjcet.attendance.entity.Student;
import jjcet.attendance.entity.StudentBatch;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.TeacherSectionAccess;
import jjcet.attendance.entity.User;
import jjcet.attendance.repository.AttendanceRepository;
import jjcet.attendance.repository.BatchDepartmentRepository;
import jjcet.attendance.repository.BatchRepository;
import jjcet.attendance.repository.DepartmentRepository;
import jjcet.attendance.repository.SectionRepository;
import jjcet.attendance.repository.StudentBatchRepository;
import jjcet.attendance.repository.StudentRepository;
import jjcet.attendance.repository.TeacherRepository;
import jjcet.attendance.repository.TeacherSectionAccessRepository;
import jjcet.attendance.repository.UserRepository;
import jjcet.attendance.service.OrganizationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(3)
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private static final String[] FIRST_NAMES = {
            "Aarav", "Ananya", "Vikram", "Diya", "Rohan", "Kavya", "Aditya", "Sneha", "Karthik",
            "Meera", "Nikhil", "Priya", "Siddharth", "Nandini", "Arjun", "Pooja", "Rahul", "Divya",
            "Varun", "Riya", "Manoj", "Shruti", "Pranav", "Ishita", "Surya", "Lakshmi", "Deepak",
            "Harini", "Kiran", "Swathi", "Sanjay", "Keerthi", "Gokul", "Aishwarya", "Vignesh"
    };

    private static final String[] LAST_NAMES = {
            "Nair", "Sharma", "Menon", "Patel", "Rao", "Iyer", "Reddy", "Subramanian", "Krishnan",
            "Bhat", "Verma", "Joshi", "Rajan", "Pillai", "Kulkarni", "Desai", "Chandran", "Sundaram"
    };

    private final DepartmentRepository departmentRepository;
    private final BatchRepository batchRepository;
    private final BatchDepartmentRepository batchDepartmentRepository;
    private final SectionRepository sectionRepository;
    private final StudentRepository studentRepository;
    private final StudentBatchRepository studentBatchRepository;
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final TeacherSectionAccessRepository teacherSectionAccessRepository;
    private final OrganizationService organizationService;

    public DemoDataSeeder(
            DepartmentRepository departmentRepository,
            BatchRepository batchRepository,
            BatchDepartmentRepository batchDepartmentRepository,
            SectionRepository sectionRepository,
            StudentRepository studentRepository,
            StudentBatchRepository studentBatchRepository,
            AttendanceRepository attendanceRepository,
            UserRepository userRepository,
            TeacherRepository teacherRepository,
            TeacherSectionAccessRepository teacherSectionAccessRepository,
            OrganizationService organizationService) {
        this.departmentRepository = departmentRepository;
        this.batchRepository = batchRepository;
        this.batchDepartmentRepository = batchDepartmentRepository;
        this.sectionRepository = sectionRepository;
        this.studentRepository = studentRepository;
        this.studentBatchRepository = studentBatchRepository;
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.teacherRepository = teacherRepository;
        this.teacherSectionAccessRepository = teacherSectionAccessRepository;
        this.organizationService = organizationService;
    }

    @Transactional
    @Override
    public void run(String... args) {
        long existingCount = this.studentRepository.count();
        if (existingCount >= 120) {
            ensureDemoTeacherSectionAccess();
            return;
        }

        log.info("Database has {} member(s) (< 120). Seeding Axentra sample workspace data...", existingCount);
        Organization org = this.organizationService.getActiveOrganization();

        List<Department> departments = new ArrayList<>();
        departments.add(ensureDepartment("Computer Science & Engineering", "CSE", org));
        departments.add(ensureDepartment("Electronics & Communication", "ECE", org));
        departments.add(ensureDepartment("Information Technology", "IT", org));

        List<Batch> batches = new ArrayList<>();
        batches.add(ensureBatch("BATCH-2024", 2024, "Senior Cohort", org, departments));
        batches.add(ensureBatch("BATCH-2025", 2025, "Junior Cohort", org, departments));
        batches.add(ensureBatch("BATCH-2026", 2026, "Foundation Cohort", org, departments));

        Map<String, Section> sectionMap = new LinkedHashMap<>();
        for (Department dept : departments) {
            for (String secName : List.of("A", "B")) {
                Section section = ensureSection(secName, dept);
                sectionMap.put(dept.getDepartmentCode() + "-" + secName, section);
            }
        }

        Teacher marker = this.userRepository.findByUserIdIgnoreCase("ADMIN001")
                .flatMap(u -> this.teacherRepository.findByUserId(u.getId()))
                .orElseGet(() -> this.teacherRepository.findAll().stream().findFirst().orElse(null));

        int[] batchYears = {4, 3, 2};
        String[] batchPrefix = {"24", "25", "26"};
        List<Student> seededStudents = new ArrayList<>();
        int nameCursor = 0;

        for (int dIdx = 0; dIdx < departments.size(); dIdx++) {
            Department dept = departments.get(dIdx);
            for (String secName : List.of("A", "B")) {
                Section sec = sectionMap.get(dept.getDepartmentCode() + "-" + secName);
                for (int i = 1; i <= 21; i++) {
                    int cohortIdx = (i - 1) % batches.size();
                    Batch batch = batches.get(cohortIdx);
                    int yearLevel = batchYears[cohortIdx];
                    String regNo = String.format("AXN%s%s%s%03d",
                            batchPrefix[cohortIdx], dept.getDepartmentCode(), secName, i);

                    Student existing = this.studentRepository.findByRegisterNumberIgnoreCase(regNo).orElse(null);
                    if (existing == null) {
                        String fullName = FIRST_NAMES[nameCursor % FIRST_NAMES.length] + " "
                                + LAST_NAMES[(nameCursor / FIRST_NAMES.length + i + dIdx) % LAST_NAMES.length];
                        nameCursor++;

                        Student student = Student.builder()
                                .studentName(fullName)
                                .registerNumber(regNo)
                                .gender((i + dIdx) % 3 == 0 ? "Female" : "Male")
                                .department(dept)
                                .section(sec)
                                .academicYear(yearLevel)
                                .hosteller((i % 3) == 0)
                                .eveningClassEnabled((i % 4) == 0)
                                .active(true)
                                .organization(org)
                                .build();
                        existing = this.studentRepository.save(student);
                    }
                    if (!this.studentBatchRepository.existsByStudentAndBatch(existing, batch)) {
                        this.studentBatchRepository.save(StudentBatch.builder().student(existing).batch(batch).build());
                    }
                    seededStudents.add(existing);
                }
            }
        }

        if (marker != null && !seededStudents.isEmpty()) {
            LocalDate today = LocalDate.now();
            List<LocalDate> pastDates = List.of(today.minusDays(1), today.minusDays(2), today.minusDays(3));
            List<Attendance> baselineRows = new ArrayList<>();
            for (int dayOffset = 0; dayOffset < pastDates.size(); dayOffset++) {
                LocalDate date = pastDates.get(dayOffset);
                for (Session session : List.of(Session.FN, Session.AN)) {
                    for (int idx = 0; idx < seededStudents.size(); idx++) {
                        Student s = seededStudents.get(idx);
                        if (this.attendanceRepository.findByStudentAndDateAndSession(s, date, session).isPresent()) {
                            continue;
                        }
                        int mod = (idx + dayOffset * 7 + (session == Session.AN ? 3 : 0)) % 20;
                        Status status = mod < 16 ? Status.P : (mod < 19 ? Status.A : Status.OD);
                        baselineRows.add(Attendance.builder()
                                .student(s)
                                .markedBy(marker)
                                .department(s.getDepartment())
                                .sectionSnapshot(s.getSection())
                                .date(date)
                                .session(session)
                                .status(status)
                                .isDemoTemp(false)
                                .build());
                    }
                }
            }
            if (!baselineRows.isEmpty()) {
                this.attendanceRepository.saveAll(baselineRows);
            }
        }

        ensureDemoTeacherSectionAccess();
        log.info("Seeded {} members across 3 departments, 3 batches, and 6 sections successfully.",
                this.studentRepository.count());
    }

    private Department ensureDepartment(String name, String code, Organization org) {
        return this.departmentRepository.findByDepartmentCode(code)
                .or(() -> this.departmentRepository.findByNameIgnoreCase(name))
                .orElseGet(() -> this.departmentRepository.save(Department.builder()
                        .name(name)
                        .departmentCode(code)
                        .active(true)
                        .organization(org)
                        .build()));
    }

    private Batch ensureBatch(String name, int year, String note, Organization org, List<Department> departments) {
        Batch batch = this.batchRepository.findByNameIgnoreCaseAndBatchYear(name, year)
                .orElseGet(() -> this.batchRepository.save(Batch.builder()
                        .name(name)
                        .batchYear(year)
                        .note(note)
                        .active(true)
                        .organization(org)
                        .build()));
        List<Long> linkedDeptIds = this.batchDepartmentRepository.findByBatchId(batch.getId()).stream()
                .map(bd -> bd.getDepartment().getId())
                .toList();
        for (Department dept : departments) {
            if (!linkedDeptIds.contains(dept.getId())) {
                this.batchDepartmentRepository.save(BatchDepartment.builder().batch(batch).department(dept).build());
            }
        }
        return batch;
    }

    private Section ensureSection(String sectionName, Department dept) {
        return this.sectionRepository.findBySectionNameIgnoreCaseAndDepartmentId(sectionName, dept.getId())
                .orElseGet(() -> {
                    Section sec = new Section();
                    sec.setSectionName(sectionName);
                    sec.setDepartment(dept);
                    sec.setActive(true);
                    return this.sectionRepository.save(sec);
                });
    }

    private void ensureDemoTeacherSectionAccess() {
        User demo = this.userRepository.findByUserIdIgnoreCase("demo").orElse(null);
        if (demo == null) {
            return;
        }
        Teacher demoTeacher = this.teacherRepository.findByUserId(demo.getId()).orElse(null);
        if (demoTeacher == null) {
            return;
        }
        List<Section> activeSections = this.sectionRepository.findByActiveTrue();
        for (Section sec : activeSections) {
            if (!this.teacherSectionAccessRepository.existsByTeacherAndSection(demoTeacher, sec)) {
                TeacherSectionAccess access = new TeacherSectionAccess();
                access.setTeacher(demoTeacher);
                access.setSection(sec);
                this.teacherSectionAccessRepository.save(access);
            }
        }
    }
}
