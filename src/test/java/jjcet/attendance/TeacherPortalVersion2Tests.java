package jjcet.attendance;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import jjcet.attendance.dto.request.AttendanceRequest;
import jjcet.attendance.dto.request.LoginRequest;
import jjcet.attendance.entity.AttendanceUnlock;
import jjcet.attendance.entity.Department;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.Section;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Status;
import jjcet.attendance.entity.Student;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.TeacherSectionAccess;
import jjcet.attendance.entity.User;
import jjcet.attendance.repository.AttendanceRepository;
import jjcet.attendance.repository.AttendanceUnlockRepository;
import jjcet.attendance.repository.DepartmentRepository;
import jjcet.attendance.repository.SectionRepository;
import jjcet.attendance.repository.StudentRepository;
import jjcet.attendance.repository.SystemSettingRepository;
import jjcet.attendance.repository.TeacherRepository;
import jjcet.attendance.repository.TeacherSectionAccessRepository;
import jjcet.attendance.repository.UserRepository;
import jjcet.attendance.service.SessionWindowService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TeacherPortalVersion2Tests {

    @Autowired
    private WebApplicationContext webApplicationContext;
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private SectionRepository sectionRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private TeacherSectionAccessRepository teacherSectionAccessRepository;
    @Autowired
    private AttendanceUnlockRepository attendanceUnlockRepository;
    @Autowired
    private AttendanceRepository attendanceRepository;
    @Autowired
    private SystemSettingRepository systemSettingRepository;
    @Autowired
    private SessionWindowService sessionWindowService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private static String teacherToken;
    private static String adminToken;
    private static Teacher sectionlessTeacher;
    private static Teacher assignedTeacher;
    private static Department testDept;
    private static Section testSecA;
    private static Section testSecB;
    private static Student studentInA;
    private static Student studentInB;

    @BeforeEach
    void setupMockMvc() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    @Order(1)
    @DisplayName("Setup: create department, sections, test teachers, and students")
    void setupFixture() throws Exception {
        testDept = departmentRepository.save(Department.builder()
                .name("V2 Test Department")
                .departmentCode("V2D")
                .active(true)
                .build());

        testSecA = sectionRepository.save(Section.builder()
                .sectionName("TEST-CSE A")
                .department(testDept)
                .active(true)
                .build());

        testSecB = sectionRepository.save(Section.builder()
                .sectionName("TEST-CSE B")
                .department(testDept)
                .active(true)
                .build());

        // Teacher 1: Sectionless
        User user1 = userRepository.save(User.builder()
                .fullName("Sectionless Teacher")
                .userId("TEACHER_V2_SECTIONLESS")
                .email("v2sectionless@jjcet.ac.in")
                .password(passwordEncoder.encode("Teacher@123"))
                .role(Role.TEACHER)
                .active(true)
                .build());
        sectionlessTeacher = teacherRepository.save(Teacher.builder()
                .user(user1)
                .employeeId("TCH-V2-001")
                .fullName("Sectionless Teacher")
                .email("v2sectionless@jjcet.ac.in")
                .active(true)
                .build());

        // Teacher 2: Assigned to Section A
        User user2 = userRepository.save(User.builder()
                .fullName("Assigned Teacher")
                .userId("TEACHER_V2_ASSIGNED")
                .email("v2assigned@jjcet.ac.in")
                .password(passwordEncoder.encode("Teacher@123"))
                .role(Role.TEACHER)
                .active(true)
                .build());
        assignedTeacher = teacherRepository.save(Teacher.builder()
                .user(user2)
                .employeeId("TCH-V2-002")
                .fullName("Assigned Teacher")
                .email("v2assigned@jjcet.ac.in")
                .active(true)
                .build());

        teacherSectionAccessRepository.save(TeacherSectionAccess.builder()
                .teacher(assignedTeacher)
                .section(testSecA)
                .build());

        // Student 1 in Section A
        studentInA = studentRepository.save(Student.builder()
                .studentName("Student Section A")
                .registerNumber("811323901991")
                .department(testDept)
                .section(testSecA)
                .academicYear(2)
                .active(true)
                .build());

        // Student 2 in Section B (unassigned to assignedTeacher)
        studentInB = studentRepository.save(Student.builder()
                .studentName("Student Section B")
                .registerNumber("811323901992")
                .department(testDept)
                .section(testSecB)
                .academicYear(2)
                .active(true)
                .build());

        // Unlock FN session today for test suite if not already unlocked
        if (attendanceUnlockRepository.findByDateAndSession(LocalDate.now(), Session.FN).isEmpty()) {
            attendanceUnlockRepository.save(AttendanceUnlock.builder()
                    .date(LocalDate.now())
                    .session(Session.FN)
                    .unlocked(true)
                    .reason("Test Unlock")
                    .updatedBy("ADMIN")
                    .build());
        }
    }

    private String getSectionlessTeacherToken() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setIdentifier("v2sectionless@jjcet.ac.in");
        req.setPassword("Teacher@123");
        MvcResult r = this.mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();
        return objectMapper.readTree(r.getResponse().getContentAsString()).get("token").asText();
    }

    private String getAssignedTeacherToken() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setIdentifier("v2assigned@jjcet.ac.in");
        req.setPassword("Teacher@123");
        MvcResult r = this.mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();
        return objectMapper.readTree(r.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    @Order(2)
    @DisplayName("13.1 & 12.2: Teacher with no sections sees empty grid and zero summary")
    void sectionlessTeacherGridAndSummaryEmpty() throws Exception {
        String token = getSectionlessTeacherToken();

        // Grid returns empty list
        this.mockMvc.perform(MockMvcRequestBuilders.get("/api/teacher/students/grid")
                .header("Authorization", "Bearer " + token))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data").isArray())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.length()").value(0));

        // Summary returns 0 for all counts
        this.mockMvc.perform(MockMvcRequestBuilders.get("/api/teacher/attendance/summary")
                .header("Authorization", "Bearer " + token))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.total").value(0))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.unmarked").value(0));
    }

    @Test
    @Order(3)
    @DisplayName("13.5 & 12.2: Closed session viewing allowed: GET /api/teacher/students/grid returns students")
    void closedSessionViewingAllowed() throws Exception {
        String token = getAssignedTeacherToken();

        // Query grid for AN session (which is locked by default in test profile)
        this.mockMvc.perform(MockMvcRequestBuilders.get("/api/teacher/students/grid?session=AN")
                .header("Authorization", "Bearer " + token))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data").isArray())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].registerNumber").value("811323901991"));
    }

    @Test
    @Order(4)
    @DisplayName("13.8 & 12.2: Status filter 'UNMARKED' returns only unmarked students")
    void filterUnmarkedStudents() throws Exception {
        String token = getAssignedTeacherToken();

        this.mockMvc.perform(MockMvcRequestBuilders.get("/api/teacher/students/grid?session=FN&markStatus=UNMARKED")
                .header("Authorization", "Bearer " + token))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data").isArray())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].markState").value("Not marked"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data[0].status").doesNotExist());
    }

    @Test
    @Order(5)
    @DisplayName("13.4, 11.1 & 12.1: Save blocked outside session window with exact A7 format")
    void saveBlockedOutsideSessionWindow() throws Exception {
        String token = getAssignedTeacherToken();

        // Dynamically find a closed session (AN or EV or FN depending on current time)
        Session closedSession = null;
        for (Session s : List.of(Session.AN, Session.EV, Session.FN)) {
            if (!sessionWindowService.isSessionActive(s, LocalTime.now(), LocalDate.now())) {
                closedSession = s;
                break;
            }
        }
        Assertions.assertNotNull(closedSession, "There must be at least one closed session");

        AttendanceRequest req = new AttendanceRequest();
        req.setStudentId(studentInA.getId());
        req.setDate(LocalDate.now());
        req.setSession(closedSession);
        req.setStatus(Status.P);

        MvcResult result = this.mockMvc.perform(MockMvcRequestBuilders.post("/api/teacher/attendance/bulk")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(List.of(req))))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        Assertions.assertTrue(body.contains(closedSession.name() + " is closed. Saving is allowed from"), "Message must match A7 format: " + body);
    }

    @Test
    @Order(6)
    @DisplayName("13.9, 12.4 & 8.3: Save one changed row sends only that row, unmarked stays unmarked")
    void saveOneChangedRowOnly() throws Exception {
        String token = getAssignedTeacherToken();

        AttendanceRequest req = new AttendanceRequest();
        req.setStudentId(studentInA.getId());
        req.setDate(LocalDate.now());
        req.setSession(Session.FN);
        req.setStatus(Status.P);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/api/teacher/attendance/bulk")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(List.of(req))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.savedCount").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.totalSubmitted").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.rejected.length()").value(0));
    }

    @Test
    @Order(7)
    @DisplayName("13.12, 12.4 & A2: Force partial save (assigned + unassigned section) returns A2 rejected list")
    void partialSaveWithRejectedStudent() throws Exception {
        String token = getAssignedTeacherToken();

        AttendanceRequest req1 = new AttendanceRequest();
        req1.setStudentId(studentInA.getId());
        req1.setDate(LocalDate.now());
        req1.setSession(Session.FN);
        req1.setStatus(Status.P);

        // Student in Section B (unassigned section)
        AttendanceRequest req2 = new AttendanceRequest();
        req2.setStudentId(studentInB.getId());
        req2.setDate(LocalDate.now());
        req2.setSession(Session.FN);
        req2.setStatus(Status.P);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/api/teacher/attendance/bulk")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(List.of(req1, req2))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.savedCount").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.totalSubmitted").value(2))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.rejected[0].registerNo").value("811323901992"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.rejected[0].reason").value("(not in your sections)"));
    }

    @Test
    @Order(8)
    @DisplayName("13.14 & 12.5: Marking student in unassigned section through console/API is rejected with 403 Forbidden")
    void markStudentInUnassignedSectionDenied() throws Exception {
        String token = getAssignedTeacherToken();

        AttendanceRequest req = new AttendanceRequest();
        req.setStudentId(studentInB.getId()); // Section B is NOT assigned
        req.setDate(LocalDate.now());
        req.setSession(Session.FN);
        req.setStatus(Status.P);

        this.mockMvc.perform(MockMvcRequestBuilders.post("/api/teacher/attendance/bulk")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(List.of(req))))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    @Order(9)
    @DisplayName("12.3: GET /api/teacher/attendance/summary returns accurate total, present, absent, onDuty, unmarked")
    void summaryCountsAccurate() throws Exception {
        String token = getAssignedTeacherToken();

        this.mockMvc.perform(MockMvcRequestBuilders.get("/api/teacher/attendance/summary?session=FN&date=" + LocalDate.now())
                .header("Authorization", "Bearer " + token))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.total").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.present").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.absent").value(0))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.unmarked").value(0));
    }

    @AfterAll
    void cleanup() {
        this.attendanceUnlockRepository.deleteAll();
    }
}
