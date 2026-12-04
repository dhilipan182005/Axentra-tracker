package jjcet.attendance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import jjcet.attendance.dto.request.CorrectionRequestDto;
import jjcet.attendance.dto.request.LoginRequest;
import jjcet.attendance.dto.request.UpdateOrganizationRequest;
import jjcet.attendance.dto.request.UpdateUserRoleRequest;
import jjcet.attendance.dto.response.CoAdminScopeDto;
import jjcet.attendance.entity.Batch;
import jjcet.attendance.entity.BatchDepartment;
import jjcet.attendance.entity.Department;
import jjcet.attendance.entity.Organization;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.ScopeType;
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
import jjcet.attendance.repository.CoAdminPermissionRepository;
import jjcet.attendance.repository.CoAdminScopeRepository;
import jjcet.attendance.repository.DepartmentRepository;
import jjcet.attendance.repository.OrganizationRepository;
import jjcet.attendance.repository.SectionRepository;
import jjcet.attendance.repository.StudentBatchRepository;
import jjcet.attendance.repository.StudentRepository;
import jjcet.attendance.repository.TeacherRepository;
import jjcet.attendance.repository.TeacherSectionAccessRepository;
import jjcet.attendance.repository.UserRepository;
import jjcet.attendance.service.RegistrationNumberService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
public class AxentraRbacAndBugFixTests {

    @Autowired private WebApplicationContext webApplicationContext;
    private MockMvc mockMvc;

    @Autowired private ObjectMapper objectMapper;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private UserRepository userRepository;
    @Autowired private TeacherRepository teacherRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private BatchRepository batchRepository;
    @Autowired private BatchDepartmentRepository batchDepartmentRepository;
    @Autowired private SectionRepository sectionRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private StudentBatchRepository studentBatchRepository;
    @Autowired private TeacherSectionAccessRepository teacherSectionAccessRepository;
    @Autowired private AttendanceRepository attendanceRepository;
    @Autowired private OrganizationRepository organizationRepository;
    @Autowired private CoAdminPermissionRepository coAdminPermissionRepository;
    @Autowired private CoAdminScopeRepository coAdminScopeRepository;
    @Autowired private RegistrationNumberService registrationNumberService;

    @Value("${app.admin.id:ADMIN001}")
    private String adminUserId;

    @Value("${app.admin.password:Admin@123}")
    private String adminPassword;

    private String adminToken;
    private String operatorToken;
    private User operatorUser;
    private Teacher operatorTeacher;
    private Department deptOne;
    private Department deptTwo;
    private Batch batchAlpha;
    private Section secOne;
    private Section secTwo;
    private Student studentOne;
    private Student studentTwo;

    @BeforeEach
    void setupMockMvc() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @BeforeAll
    void setupFixtures() throws Exception {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        Organization org = organizationRepository.findFirstByActiveTrueOrderByIdAsc()
                .orElseGet(() -> organizationRepository.save(Organization.builder()
                        .orgCode("AXW01")
                        .orgName("Axentra Workspace")
                        .orgType("ORGANIZATION")
                        .unitLabel("Department")
                        .cohortLabel("Batch")
                        .groupLabel("Section")
                        .memberLabel("Member")
                        .operatorLabel("User")
                        .adminRoleLabel("Admin")
                        .coAdminRoleLabel("Co-Admin")
                        .userRoleLabel("User")
                        .idFormatPrefix("AXN")
                        .active(true)
                        .build()));

        deptOne = new Department();
        deptOne.setName("Axentra Unit Alpha");
        deptOne.setDepartmentCode("AXA");
        deptOne.setActive(true);
        deptOne.setOrganization(org);
        deptOne = departmentRepository.save(deptOne);

        deptTwo = new Department();
        deptTwo.setName("Axentra Unit Beta");
        deptTwo.setDepartmentCode("AXB");
        deptTwo.setActive(true);
        deptTwo.setOrganization(org);
        deptTwo = departmentRepository.save(deptTwo);

        secOne = new Section();
        secOne.setSectionName("AXA-1");
        secOne.setDepartment(deptOne);
        secOne.setActive(true);
        secOne.setCreatedAt(LocalDateTime.now());
        secOne.setUpdatedAt(LocalDateTime.now());
        secOne = sectionRepository.save(secOne);

        secTwo = new Section();
        secTwo.setSectionName("AXB-1");
        secTwo.setDepartment(deptTwo);
        secTwo.setActive(true);
        secTwo.setCreatedAt(LocalDateTime.now());
        secTwo.setUpdatedAt(LocalDateTime.now());
        secTwo = sectionRepository.save(secTwo);

        batchAlpha = new Batch();
        batchAlpha.setName("AX_COHORT_2026");
        batchAlpha.setBatchYear(2026);
        batchAlpha.setActive(true);
        batchAlpha.setCreatedAt(LocalDateTime.now());
        batchAlpha.setOrganization(org);
        batchAlpha = batchRepository.save(batchAlpha);

        BatchDepartment bd = BatchDepartment.builder().batch(batchAlpha).department(deptOne).build();
        batchDepartmentRepository.save(bd);

        studentOne = Student.builder()
                .studentName("Axentra Member One")
                .registerNumber("AXN26AXA001")
                .department(deptOne)
                .section(secOne)
                .academicYear(1)
                .hosteller(false)
                .eveningClassEnabled(false)
                .active(true)
                .organization(org)
                .build();
        studentOne = studentRepository.save(studentOne);

        studentTwo = Student.builder()
                .studentName("Axentra Member Two")
                .registerNumber("AXN26AXB002")
                .department(deptTwo)
                .section(secTwo)
                .academicYear(1)
                .hosteller(false)
                .eveningClassEnabled(false)
                .active(true)
                .organization(org)
                .build();
        studentTwo = studentRepository.save(studentTwo);

        studentBatchRepository.save(StudentBatch.builder().student(studentOne).batch(batchAlpha).build());

        operatorUser = User.builder()
                .fullName("Axentra Operator Hybrid")
                .userId("AX_OPERATOR_01")
                .email("ax_operator_01@axentra.io")
                .password(passwordEncoder.encode("Axentra@123"))
                .role(Role.USER)
                .active(true)
                .operatorModeEnabled(true)
                .failedLoginAttempts(0)
                .organization(org)
                .build();
        operatorUser = userRepository.save(operatorUser);

        operatorTeacher = new Teacher();
        operatorTeacher.setUser(operatorUser);
        operatorTeacher.setEmployeeId("AX_OPERATOR_01");
        operatorTeacher.setDepartment(deptOne);
        operatorTeacher.setFullName("Axentra Operator Hybrid");
        operatorTeacher.setEmail("ax_operator_01@axentra.io");
        operatorTeacher.setAccessType("FULL");
        operatorTeacher = teacherRepository.save(operatorTeacher);

        TeacherSectionAccess batchScope = new TeacherSectionAccess();
        batchScope.setTeacher(operatorTeacher);
        batchScope.setScopeType(ScopeType.BATCH);
        batchScope.setScopeId(batchAlpha.getId());
        teacherSectionAccessRepository.save(batchScope);

        adminToken = loginAndGetToken(adminUserId, adminPassword);
        operatorToken = loginAndGetToken("AX_OPERATOR_01", "Axentra@123");
    }

    @AfterAll
    void cleanupDefaults() throws Exception {
        if (adminToken != null) {
            UpdateOrganizationRequest resetOrg = UpdateOrganizationRequest.builder()
                    .orgCode("AXW01")
                    .orgName("Axentra Workspace")
                    .orgType("ORGANIZATION")
                    .unitLabel("Department")
                    .cohortLabel("Batch")
                    .groupLabel("Section")
                    .memberLabel("Member")
                    .operatorLabel("User")
                    .adminRoleLabel("Admin")
                    .coAdminRoleLabel("Co-Admin")
                    .userRoleLabel("User")
                    .idFormatPrefix("AXN")
                    .adminPassword(adminPassword)
                    .build();
            mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/organization")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(resetOrg)))
                    .andReturn();
        }
    }

    private String loginAndGetToken(String identifier, String password) throws Exception {
        LoginRequest req = new LoginRequest();
        req.setIdentifier(identifier);
        req.setPassword(password);
        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    @Order(1)
    @DisplayName("Org config & custom role renaming work and block non-admins")
    void testOrganizationConfigAndRoleRenaming() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/org/config"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.orgCode").value("AXW01"));

        UpdateOrganizationRequest update = UpdateOrganizationRequest.builder()
                .orgCode("AXG99")
                .orgName("Axentra™ Municipal Authority")
                .orgType("ORGANIZATION")
                .unitLabel("Division")
                .cohortLabel("Cadre")
                .groupLabel("Unit")
                .memberLabel("Member")
                .operatorLabel("Supervisor")
                .adminRoleLabel("Chief Director")
                .coAdminRoleLabel("Deputy Director")
                .userRoleLabel("Field Supervisor")
                .idFormatPrefix("AXG")
                .adminPassword(adminPassword)
                .build();

        mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/organization")
                        .header("Authorization", "Bearer " + operatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        UpdateOrganizationRequest badPwdUpdate = UpdateOrganizationRequest.builder()
                .orgName("Axentra™ Municipal Authority")
                .adminPassword("WrongPassword123")
                .build();
        mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/organization")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badPwdUpdate)))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/organization")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.coAdminRoleLabel").value("Deputy Director"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.idFormatPrefix").value("AXG"));

        String generated = registrationNumberService.generateMemberId("DIV", 2026, 7);
        Assertions.assertEquals("AXG26DIV007", generated);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/auth/me")
                        .header("Authorization", "Bearer " + operatorToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.roleDisplayName").value("Field Supervisor"));
    }

    @Test
    @Order(2)
    @DisplayName("Promote user to Co-Admin with Teacher/Operator hybrid access, granular perms, and department scope")
    void testGranularCoAdminRbacAndHybridMode() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.get("/api/admin/users/access")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data").isArray());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/admin/users/access")
                        .header("Authorization", "Bearer " + operatorToken))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        UpdateUserRoleRequest promoteMissingPwd = UpdateUserRoleRequest.builder()
                .role("CO_ADMIN")
                .active(true)
                .operatorModeEnabled(true)
                .permissions(List.of("VIEW_ANALYTICS", "MANAGE_STRUCTURE", "MARK_ATTENDANCE"))
                .adminScopes(List.of(CoAdminScopeDto.builder().scopeType("DEPARTMENT").departmentId(deptOne.getId()).build()))
                .build();

        mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/users/" + operatorUser.getId() + "/role")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(promoteMissingPwd)))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        UpdateUserRoleRequest promoteWrongPwd = UpdateUserRoleRequest.builder()
                .role("CO_ADMIN")
                .active(true)
                .operatorModeEnabled(true)
                .permissions(List.of("VIEW_ANALYTICS"))
                .adminPassword("WrongAdminPassword")
                .build();

        mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/users/" + operatorUser.getId() + "/role")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(promoteWrongPwd)))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        UpdateUserRoleRequest promote = UpdateUserRoleRequest.builder()
                .role("CO_ADMIN")
                .active(true)
                .operatorModeEnabled(true)
                .permissions(List.of("VIEW_ANALYTICS", "MANAGE_STRUCTURE", "MARK_ATTENDANCE"))
                .adminScopes(List.of(CoAdminScopeDto.builder().scopeType("DEPARTMENT").departmentId(deptOne.getId()).build()))
                .adminPassword(adminPassword)
                .build();

        mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/users/" + operatorUser.getId() + "/role")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(promote)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.role").value("CO_ADMIN"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.roleDisplayName").value("Deputy Director"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.operatorModeEnabled").value(true));

        String coAdminToken = loginAndGetToken("AX_OPERATOR_01", "Axentra@123");

        mockMvc.perform(MockMvcRequestBuilders.get("/api/admin/users/access")
                        .header("Authorization", "Bearer " + coAdminToken))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/admin/stats")
                        .header("Authorization", "Bearer " + coAdminToken))
                .andExpect(MockMvcResultMatchers.status().isOk());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/admin/audit-logs")
                        .header("Authorization", "Bearer " + coAdminToken))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/admin/students/" + studentOne.getId())
                        .header("Authorization", "Bearer " + coAdminToken))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/departments/" + deptTwo.getId() + "/toggle")
                        .header("Authorization", "Bearer " + coAdminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\":false}"))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/teacher/sections")
                        .header("Authorization", "Bearer " + coAdminToken))
                .andExpect(MockMvcResultMatchers.status().isOk());
        mockMvc.perform(MockMvcRequestBuilders.get("/api/user/sections")
                        .header("Authorization", "Bearer " + coAdminToken))
                .andExpect(MockMvcResultMatchers.status().isOk());

        promote.setOperatorModeEnabled(false);
        mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/users/" + operatorUser.getId() + "/role")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(promote)))
                .andExpect(MockMvcResultMatchers.status().isOk());

        String noOperatorCoAdminToken = loginAndGetToken("AX_OPERATOR_01", "Axentra@123");
        mockMvc.perform(MockMvcRequestBuilders.get("/api/teacher/sections")
                        .header("Authorization", "Bearer " + noOperatorCoAdminToken))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        promote.setOperatorModeEnabled(true);
        mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/users/" + operatorUser.getId() + "/role")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(promote)))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @Order(3)
    @DisplayName("Block demoting last active ADMIN account")
    void testPreventLastAdminDemotion() throws Exception {
        User bootstrapAdmin = userRepository.findByUserIdIgnoreCase(adminUserId).orElseThrow();
        UpdateUserRoleRequest demote = UpdateUserRoleRequest.builder()
                .role("CO_ADMIN")
                .active(true)
                .permissions(List.of("VIEW_ANALYTICS"))
                .adminPassword(adminPassword)
                .build();

        mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/users/" + bootstrapAdmin.getId() + "/role")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(demote)))
                .andExpect(MockMvcResultMatchers.status().isForbidden())
                .andExpect(MockMvcResultMatchers.jsonPath("$.code").value("LAST_ACTIVE_ADMIN_PROTECTED"));
    }

    @Test
    @Order(4)
    @DisplayName("Regression: department toggle, batch-scoped unmarked attendance & correction on unmarked slot")
    void testPart4BugFixRegressions() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/departments/" + deptTwo.getId() + "/toggle")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\":false}"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.active").value(false));

        mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/departments/" + deptTwo.getId() + "/toggle")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\":true}"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.active").value(true));

        String coAdminOpToken = loginAndGetToken("AX_OPERATOR_01", "Axentra@123");
        mockMvc.perform(MockMvcRequestBuilders.get("/api/admin/attendance/unmarked")
                        .header("Authorization", "Bearer " + coAdminOpToken)
                        .param("date", LocalDate.now().toString())
                        .param("session", "FN")
                        .param("departmentId", String.valueOf(deptOne.getId())))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.unmarkedCount").isNumber());

        CorrectionRequestDto reqDto = CorrectionRequestDto.builder()
                .scopeType("STUDENT")
                .scopeId(studentOne.getId())
                .targetDate(LocalDate.now().minusDays(1))
                .session(Session.FN)
                .oldStatus(null)
                .newStatus(Status.P)
                .reason("Biometric sync delay verification by supervisor")
                .build();

        MvcResult createRes = mockMvc.perform(MockMvcRequestBuilders.post("/api/corrections")
                        .header("Authorization", "Bearer " + coAdminOpToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqDto)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        Long correctionId = objectMapper.readTree(createRes.getResponse().getContentAsString())
                .get("data").get("id").asLong();

        mockMvc.perform(MockMvcRequestBuilders.post("/api/corrections/" + correctionId + "/approve")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.status").value("APPROVED"));

        reqDto.setSession(Session.AN);
        mockMvc.perform(MockMvcRequestBuilders.post("/api/corrections/direct")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "scopeType", "STUDENT",
                                "scopeId", studentOne.getId(),
                                "targetDate", LocalDate.now().minusDays(1).toString(),
                                "session", "AN",
                                "newStatus", "OD",
                                "reason", "Official field duty override approved by director"
                        ))))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.status").value("APPROVED"));
    }

    @Test
    @Order(5)
    @DisplayName("Passwordless demo login works and blocks admin escalations")
    void testPasswordlessDemoViewerLogin() throws Exception {
        MvcResult res = mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"demo\",\"password\":\"\"}"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.token").isNotEmpty())
                .andExpect(MockMvcResultMatchers.jsonPath("$.role").value("CO_ADMIN"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.operatorModeEnabled").value(true))
                .andReturn();

        String demoToken = objectMapper.readTree(res.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(MockMvcRequestBuilders.get("/api/admin/stats")
                        .header("Authorization", "Bearer " + demoToken))
                .andExpect(MockMvcResultMatchers.status().isOk());
        mockMvc.perform(MockMvcRequestBuilders.get("/api/teacher/sections")
                        .header("Authorization", "Bearer " + demoToken))
                .andExpect(MockMvcResultMatchers.status().isOk());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/admin/users/access")
                        .header("Authorization", "Bearer " + demoToken))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
        mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/change-password")
                        .header("Authorization", "Bearer " + demoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"anything\",\"newPassword\":\"NewPass@123\"}"))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    @Order(6)
    @DisplayName("Password-verified user creation and full role lifecycle (USER <-> CO_ADMIN <-> ADMIN) + change-password")
    void testCreateUserAndChangePassword() throws Exception {
        String createPayloadWrongPwd = objectMapper.writeValueAsString(Map.of(
                "fullName", "Lifecycle Operator",
                "userId", "AX_LIFECYCLE_01",
                "email", "lifecycle01@axentra.io",
                "password", "Initial@123",
                "role", "USER",
                "adminPassword", "BadAdminPwd"
        ));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/admin/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayloadWrongPwd))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        String createPayloadValid = objectMapper.writeValueAsString(Map.of(
                "fullName", "Lifecycle Operator",
                "userId", "AX_LIFECYCLE_01",
                "email", "lifecycle01@axentra.io",
                "password", "Initial@123",
                "role", "USER",
                "operatorModeEnabled", true,
                "adminPassword", adminPassword
        ));

        MvcResult createdRes = mockMvc.perform(MockMvcRequestBuilders.post("/api/admin/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayloadValid))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.userId").value("AX_LIFECYCLE_01"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.role").value("USER"))
                .andReturn();

        Long createdId = objectMapper.readTree(createdRes.getResponse().getContentAsString()).get("data").get("id").asLong();

        UpdateUserRoleRequest toAdmin = UpdateUserRoleRequest.builder()
                .role("ADMIN")
                .active(true)
                .operatorModeEnabled(true)
                .adminPassword(adminPassword)
                .build();
        mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/users/" + createdId + "/role")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(toAdmin)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.role").value("ADMIN"));

        UpdateUserRoleRequest backToUser = UpdateUserRoleRequest.builder()
                .role("USER")
                .active(true)
                .operatorModeEnabled(true)
                .adminPassword(adminPassword)
                .build();
        mockMvc.perform(MockMvcRequestBuilders.put("/api/admin/users/" + createdId + "/role")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(backToUser)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.role").value("USER"));

        String opToken = loginAndGetToken("AX_LIFECYCLE_01", "Initial@123");
        mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/change-password")
                        .header("Authorization", "Bearer " + opToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"Initial@123\",\"newPassword\":\"UpdatedPass@123\"}"))
                .andExpect(MockMvcResultMatchers.status().isOk());

        loginAndGetToken("AX_LIFECYCLE_01", "UpdatedPass@123");
    }

    @Test
    @Order(9)
    @DisplayName("DemoDataSeeder populates 120+ members and demo temporary attendance auto-deletes on logout")
    void testDemoSeederAndTemporaryAttendanceCleanupOnLogout() throws Exception {
        Assertions.assertTrue(studentRepository.count() >= 120, "DemoDataSeeder must seed >= 120 members");
        Assertions.assertTrue(departmentRepository.count() >= 3, "DemoDataSeeder must seed >= 3 departments");
        Assertions.assertTrue(batchRepository.count() >= 3, "DemoDataSeeder must seed >= 3 batches");

        long baselinePermanentCount = attendanceRepository.count() - attendanceRepository.countByIsDemoTempTrue();
        Assertions.assertTrue(baselinePermanentCount > 0, "Baseline permanent attendance must exist");

        String demoToken = loginAndGetToken("demo", "");

        Student seededStudent = studentRepository.findByRegisterNumberIgnoreCase("AXN24CSEA001")
                .orElseGet(() -> studentRepository.findAll().get(0));

        String bulkPayload = objectMapper.writeValueAsString(List.of(Map.of(
                "studentId", seededStudent.getId(),
                "session", "FN",
                "status", "P",
                "date", java.time.LocalDate.now().toString()
        )));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/teacher/attendance/bulk")
                        .header("Authorization", "Bearer " + demoToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bulkPayload))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.savedCount").value(1));

        Assertions.assertTrue(attendanceRepository.countByIsDemoTempTrue() >= 1,
                "Attendance saved by demo must be flagged isDemoTemp=true");

        mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/logout")
                        .header("Authorization", "Bearer " + demoToken))
                .andExpect(MockMvcResultMatchers.status().isOk());

        Assertions.assertEquals(0L, attendanceRepository.countByIsDemoTempTrue(),
                "All temporary demo attendance must be deleted on demo logout");
        long permanentAfterLogout = attendanceRepository.count() - attendanceRepository.countByIsDemoTempTrue();
        Assertions.assertEquals(baselinePermanentCount, permanentAfterLogout,
                "Permanent baseline attendance must remain untouched after demo logout cleanup");
    }
}
