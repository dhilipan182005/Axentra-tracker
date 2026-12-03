/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  jjcet.attendance.dto.request.LoginRequest
 *  jjcet.attendance.entity.AttendanceUnlock
 *  jjcet.attendance.entity.Department
 *  jjcet.attendance.entity.Role
 *  jjcet.attendance.entity.Section
 *  jjcet.attendance.entity.Session
 *  jjcet.attendance.entity.Student
 *  jjcet.attendance.entity.Teacher
 *  jjcet.attendance.entity.TeacherSectionAccess
 *  jjcet.attendance.entity.User
 *  jjcet.attendance.repository.AttendanceUnlockRepository
 *  jjcet.attendance.repository.BatchRepository
 *  jjcet.attendance.repository.DepartmentRepository
 *  jjcet.attendance.repository.SectionRepository
 *  jjcet.attendance.repository.StudentRepository
 *  jjcet.attendance.repository.TeacherRepository
 *  jjcet.attendance.repository.TeacherSectionAccessRepository
 *  jjcet.attendance.repository.UserRepository
 *  org.junit.jupiter.api.Assertions
 *  org.junit.jupiter.api.BeforeEach
 *  org.junit.jupiter.api.DisplayName
 *  org.junit.jupiter.api.MethodOrderer$OrderAnnotation
 *  org.junit.jupiter.api.Order
 *  org.junit.jupiter.api.Test
 *  org.junit.jupiter.api.TestMethodOrder
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.boot.test.context.SpringBootTest
 *  org.springframework.boot.test.context.SpringBootTest$WebEnvironment
 *  org.springframework.http.MediaType
 *  org.springframework.security.crypto.password.PasswordEncoder
 *  org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers
 *  org.springframework.test.context.ActiveProfiles
 *  org.springframework.test.web.servlet.MockMvc
 *  org.springframework.test.web.servlet.MvcResult
 *  org.springframework.test.web.servlet.RequestBuilder
 *  org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
 *  org.springframework.test.web.servlet.request.MockMvcRequestBuilders
 *  org.springframework.test.web.servlet.result.MockMvcResultMatchers
 *  org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
 *  org.springframework.test.web.servlet.setup.MockMvcBuilders
 *  org.springframework.web.context.WebApplicationContext
 */
package jjcet.attendance;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import jjcet.attendance.dto.request.LoginRequest;
import jjcet.attendance.entity.AttendanceUnlock;
import jjcet.attendance.entity.Department;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.Section;
import jjcet.attendance.entity.Session;
import jjcet.attendance.entity.Student;
import jjcet.attendance.entity.Teacher;
import jjcet.attendance.entity.TeacherSectionAccess;
import jjcet.attendance.entity.User;
import jjcet.attendance.repository.AttendanceUnlockRepository;
import jjcet.attendance.repository.BatchRepository;
import jjcet.attendance.repository.DepartmentRepository;
import jjcet.attendance.repository.SectionRepository;
import jjcet.attendance.repository.StudentRepository;
import jjcet.attendance.repository.TeacherRepository;
import jjcet.attendance.repository.TeacherSectionAccessRepository;
import jjcet.attendance.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles(value={"test"})
@TestMethodOrder(value=MethodOrderer.OrderAnnotation.class)
class TeacherSectionAccessTests {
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
    private BatchRepository batchRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private TeacherSectionAccessRepository teacherSectionAccessRepository;
    @Autowired
    private AttendanceUnlockRepository attendanceUnlockRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    private static String adminToken;
    private static String teacherToken;
    private static Department eceDept;
    private static Department cseDept;
    private static Section eceA;
    private static Section eceB;
    private static Section cseA;
    private static Teacher t001;

    TeacherSectionAccessTests() {
    }

    @BeforeEach
    void setupMockMvc() {
        this.mockMvc = ((DefaultMockMvcBuilder)MockMvcBuilders.webAppContextSetup((WebApplicationContext)this.webApplicationContext).apply(SecurityMockMvcConfigurers.springSecurity())).build();
    }

    @Test
    @Order(value=1)
    @DisplayName(value="Setup: create two departments and sections across both, one teacher assigned to a cross-department mix")
    void setupCrossDepartmentFixture() {
        eceDept = (Department)this.departmentRepository.save(Department.builder().name("Electronics and Communication Engineering (T3)").departmentCode("ECE3").active(true).build());
        cseDept = (Department)this.departmentRepository.save(Department.builder().name("Computer Science and Engineering (T3)").departmentCode("CSE3").active(true).build());
        eceA = (Section)this.sectionRepository.save(Section.builder().sectionName("ECE-A-T3").department(eceDept).active(true).build());
        eceB = (Section)this.sectionRepository.save(Section.builder().sectionName("ECE-B-T3").department(eceDept).active(true).build());
        cseA = (Section)this.sectionRepository.save(Section.builder().sectionName("CSE-A-T3").department(cseDept).active(true).build());
        User teacherUser = (User)this.userRepository.save(User.builder().fullName("T001 Section Test").userId("T001_SECTION_TEST").email("t001sectiontest@jjcet.ac.in").password(this.passwordEncoder.encode((CharSequence)"Teacher@123")).role(Role.TEACHER).active(true).failedLoginAttempts(0).build());
        t001 = (Teacher)this.teacherRepository.save(Teacher.builder().user(teacherUser).employeeId("T001-SECTION-TEST").department(eceDept).fullName("T001 Section Test").email("t001sectiontest@jjcet.ac.in").active(true).build());
        this.teacherSectionAccessRepository.save(TeacherSectionAccess.builder().teacher(t001).section(eceA).build());
        this.teacherSectionAccessRepository.save(TeacherSectionAccess.builder().teacher(t001).section(eceB).build());
        this.teacherSectionAccessRepository.save(TeacherSectionAccess.builder().teacher(t001).section(cseA).build());
        this.attendanceUnlockRepository.save(AttendanceUnlock.builder().date(LocalDate.now()).session(Session.FN).unlocked(true).reason("Test unlock").updatedBy("TEST_ADMIN").build());
        Assertions.assertEquals((int)3, (int)this.teacherSectionAccessRepository.findByTeacher(t001).size());
    }

    @Test
    @Order(value=2)
    @DisplayName(value="Duplicate assignment (same teacher, same section) does not create a duplicate row")
    void duplicateAssignmentPrevented() {
        Assertions.assertThrows(Exception.class, () -> this.teacherSectionAccessRepository.saveAndFlush(TeacherSectionAccess.builder().teacher(t001).section(eceA).build()), (String)"UNIQUE(teacher_id, section_id) must reject a duplicate assignment at the DB level");
        Assertions.assertEquals((int)3, (int)this.teacherSectionAccessRepository.findByTeacher(t001).size(), (String)"Access row count must remain unchanged after the rejected duplicate attempt");
    }

    private void ensureAdminToken() throws Exception {
        if (adminToken == null) {
            LoginRequest req = new LoginRequest();
            req.setIdentifier("testadmin@jjcet.ac.in");
            req.setPassword("TestAdmin@123");
            MvcResult r = this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.post((String)"/api/auth/login", (Object[])new Object[0]).contentType(MediaType.APPLICATION_JSON)).content(this.objectMapper.writeValueAsString((Object)req))).andExpect(MockMvcResultMatchers.status().isOk()).andReturn();
            adminToken = this.objectMapper.readTree(r.getResponse().getContentAsString()).get("token").asText();
        }
    }

    private void ensureTeacherToken() throws Exception {
        if (teacherToken == null) {
            LoginRequest req = new LoginRequest();
            req.setIdentifier("t001sectiontest@jjcet.ac.in");
            req.setPassword("Teacher@123");
            MvcResult r = this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.post((String)"/api/auth/login", (Object[])new Object[0]).contentType(MediaType.APPLICATION_JSON)).content(this.objectMapper.writeValueAsString((Object)req))).andExpect(MockMvcResultMatchers.status().isOk()).andReturn();
            teacherToken = this.objectMapper.readTree(r.getResponse().getContentAsString()).get("token").asText();
        }
    }

    @Test
    @Order(value=10)
    @DisplayName(value="Teacher's own /api/teacher/sections list includes sections from BOTH departments (cross-department access works)")
    void teacherSectionsSpanMultipleDepartments() throws Exception {
        this.ensureTeacherToken();
        MvcResult result = this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/teacher/sections", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + teacherToken})).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.data", (Object[])new Object[0]).isArray()).andReturn();
        String body = result.getResponse().getContentAsString();
        Assertions.assertTrue((boolean)body.contains("ECE-A-T3"), (String)"Must include ECE section");
        Assertions.assertTrue((boolean)body.contains("CSE-A-T3"), (String)"Must include CSE section from a DIFFERENT department \u2014 proves department is not the boundary");
    }

    @Test
    @Order(value=11)
    @DisplayName(value="Admin's own /api/admin/sections returns ALL sections, unrestricted")
    void adminSeesAllSections() throws Exception {
        this.ensureAdminToken();
        this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/admin/sections", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + adminToken})).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.data", (Object[])new Object[0]).isArray());
    }

    @Test
    @Order(value=12)
    @DisplayName(value="Admin can view and update a teacher's section assignments")
    void adminCanManageTeacherSections() throws Exception {
        this.ensureAdminToken();
        this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)("/api/admin/teachers/" + t001.getId() + "/sections"), (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + adminToken})).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.data", (Object[])new Object[0]).isArray()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.data.length()", (Object[])new Object[0]).value((Object)3));
        String putBody = "{\"sectionIds\": [" + eceA.getId() + "]}";
        this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.put((String)("/api/admin/teachers/" + t001.getId() + "/sections"), (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + adminToken})).contentType(MediaType.APPLICATION_JSON)).content(putBody)).andExpect(MockMvcResultMatchers.status().isOk());
        Assertions.assertEquals((int)1, (int)this.teacherSectionAccessRepository.findByTeacher(t001).size(), (String)"Section assignment must be replaced, not appended");
        String restoreBody = "{\"sectionIds\": [" + eceA.getId() + "," + eceB.getId() + "," + cseA.getId() + "]}";
        this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.put((String)("/api/admin/teachers/" + t001.getId() + "/sections"), (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + adminToken})).contentType(MediaType.APPLICATION_JSON)).content(restoreBody)).andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @Order(value=20)
    @DisplayName(value="Teacher marking attendance for a student in an ASSIGNED section (ECE-A) succeeds")
    void teacherCanMarkAttendanceForAssignedSection() throws Exception {
        this.ensureTeacherToken();
        Student student = (Student)this.studentRepository.save(Student.builder().studentName("Assigned Section Student").registerNumber("T3REG001").department(eceDept).section(eceA).academicYear(Integer.valueOf(1)).active(true).hosteller(false).eveningClassEnabled(Boolean.valueOf(false)).build());
        String body = "[{\"studentId\":" + student.getId() + ",\"session\":\"FN\",\"status\":\"P\"}]";
        this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.post((String)"/api/teacher/attendance/bulk", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + teacherToken})).contentType(MediaType.APPLICATION_JSON)).content(body)).andExpect(MockMvcResultMatchers.status().is2xxSuccessful());
    }

    @Test
    @Order(value=21)
    @DisplayName(value="Teacher marking attendance for a student in an UNASSIGNED section (a fresh MECH section) is denied")
    void teacherCannotMarkAttendanceForUnassignedSection() throws Exception {
        this.ensureTeacherToken();
        Department mechDept = (Department)this.departmentRepository.save(Department.builder().name("Mechanical Engineering (T3)").departmentCode("MECH3").active(true).build());
        Section mechA = (Section)this.sectionRepository.save(Section.builder().sectionName("MECH-A-T3").department(mechDept).active(true).build());
        Student unassignedStudent = (Student)this.studentRepository.save(Student.builder().studentName("Unassigned Section Student").registerNumber("T3REG002").department(mechDept).section(mechA).academicYear(Integer.valueOf(1)).active(true).hosteller(false).eveningClassEnabled(Boolean.valueOf(false)).build());
        String body = "[{\"studentId\":" + unassignedStudent.getId() + ",\"session\":\"FN\",\"status\":\"P\"}]";
        this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.post((String)"/api/teacher/attendance/bulk", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + teacherToken})).contentType(MediaType.APPLICATION_JSON)).content(body)).andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    @Order(value=22)
    @DisplayName(value="Admin remains unrestricted: can mark attendance for the same unassigned-to-teacher section")
    void adminUnrestrictedAcrossAllSections() throws Exception {
        this.ensureAdminToken();
        Student student = this.studentRepository.findAll().stream().filter(s -> "T3REG002".equals(s.getRegisterNumber())).findFirst().orElseThrow(() -> new AssertionError((Object)"Fixture student from previous test must exist"));
        String body = "[{\"studentId\":" + student.getId() + ",\"session\":\"AN\",\"status\":\"P\"}]";
        this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.post((String)"/api/teacher/attendance/bulk", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + adminToken})).contentType(MediaType.APPLICATION_JSON)).content(body)).andExpect(MockMvcResultMatchers.status().is2xxSuccessful());
    }
}
