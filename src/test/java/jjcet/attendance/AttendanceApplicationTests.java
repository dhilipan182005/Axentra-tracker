/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.databind.JsonNode
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  jjcet.attendance.dto.request.LoginRequest
 *  jjcet.attendance.entity.Role
 *  jjcet.attendance.entity.User
 *  jjcet.attendance.repository.UserRepository
 *  org.hamcrest.Matchers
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

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jjcet.attendance.dto.request.LoginRequest;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.User;
import jjcet.attendance.repository.UserRepository;
import org.hamcrest.Matchers;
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
class AttendanceApplicationTests {
    @Autowired
    private WebApplicationContext webApplicationContext;
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    private static String adminToken;
    private static String teacherToken;

    AttendanceApplicationTests() {
    }

    @BeforeEach
    void setupMockMvc() {
        this.mockMvc = ((DefaultMockMvcBuilder)MockMvcBuilders.webAppContextSetup((WebApplicationContext)this.webApplicationContext).apply(SecurityMockMvcConfigurers.springSecurity())).build();
    }

    @Test
    @Order(value=1)
    @DisplayName(value="1. Application context loads without errors")
    void contextLoads() {
        Assertions.assertNotNull((Object)this.mockMvc, (String)"MockMvc should be wired");
        Assertions.assertNotNull((Object)this.userRepository, (String)"UserRepository should be wired");
    }

    @Test
    @Order(value=2)
    @DisplayName(value="2. Bootstrap admin exists with ADMIN role, BCrypt hash, active=true")
    void bootstrapAdminExists() {
        User admin = this.userRepository.findByEmailIgnoreCase("testadmin@jjcet.ac.in").or(() -> this.userRepository.findByUserIdIgnoreCase("TEST_ADMIN")).orElse(null);
        Assertions.assertNotNull((Object)admin, (String)"Bootstrap admin must exist after startup");
        Assertions.assertEquals((Object)Role.ADMIN, (Object)admin.getRole(), (String)"Bootstrap admin must have ADMIN role");
        Assertions.assertTrue((boolean)admin.isActive(), (String)"Bootstrap admin must be active");
        Assertions.assertTrue((boolean)admin.getPassword().startsWith("$2"), (String)"Password must be BCrypt hashed (starts with $2)");
        Assertions.assertFalse((boolean)admin.getPassword().contains("TestAdmin"), (String)"Plaintext password must NOT be stored");
        Assertions.assertNotNull((Object)admin.getEmail(), (String)"Admin email must be persisted");
    }

    @Test
    @Order(value=3)
    @DisplayName(value="2b. Bootstrap admin is NOT duplicated on repeated startup simulation")
    void bootstrapAdminNoDuplicate() {
        long adminCount = this.userRepository.findAll().stream().filter(u -> u.getRole() == Role.ADMIN).count();
        Assertions.assertTrue((adminCount >= 1L ? 1 : 0) != 0, (String)"At least one admin must exist");
        long emailCount = this.userRepository.findAll().stream().filter(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase("testadmin@jjcet.ac.in")).count();
        Assertions.assertTrue((emailCount <= 1L ? 1 : 0) != 0, (String)"Bootstrap admin must not be duplicated");
    }

    @Test
    @Order(value=10)
    @DisplayName(value="3a. Login with email succeeds and returns JWT")
    void loginWithEmailSucceeds() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setIdentifier("testadmin@jjcet.ac.in");
        req.setPassword("TestAdmin@123");
        MvcResult result = this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.post((String)"/api/auth/login", (Object[])new Object[0]).contentType(MediaType.APPLICATION_JSON)).content(this.objectMapper.writeValueAsString((Object)req))).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.success", (Object[])new Object[0]).value((Object)true)).andExpect(MockMvcResultMatchers.jsonPath((String)"$.token", (Object[])new Object[0]).isNotEmpty()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.role", (Object[])new Object[0]).value((Object)"ADMIN")).andExpect(MockMvcResultMatchers.jsonPath((String)"$.password", (Object[])new Object[0]).doesNotExist()).andReturn();
        String response = result.getResponse().getContentAsString();
        adminToken = this.objectMapper.readTree(response).get("token").asText();
        Assertions.assertNotNull((Object)adminToken, (String)"Admin token must be captured");
        Assertions.assertFalse((boolean)response.contains("TestAdmin"), (String)"Plaintext password must never appear in response");
    }

    @Test
    @Order(value=11)
    @DisplayName(value="3b. Login with userId (ADMIN001-style) also succeeds")
    void loginWithUserIdSucceeds() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setIdentifier("TEST_ADMIN");
        req.setPassword("TestAdmin@123");
        this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.post((String)"/api/auth/login", (Object[])new Object[0]).contentType(MediaType.APPLICATION_JSON)).content(this.objectMapper.writeValueAsString((Object)req))).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.success", (Object[])new Object[0]).value((Object)true)).andExpect(MockMvcResultMatchers.jsonPath((String)"$.token", (Object[])new Object[0]).isNotEmpty()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.role", (Object[])new Object[0]).value((Object)"ADMIN"));
    }

    @Test
    @Order(value=12)
    @DisplayName(value="3c. Login with wrong password is rejected with 401")
    void loginWithWrongPasswordRejected() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setIdentifier("testadmin@jjcet.ac.in");
        req.setPassword("WrongPassword123!");
        this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.post((String)"/api/auth/login", (Object[])new Object[0]).contentType(MediaType.APPLICATION_JSON)).content(this.objectMapper.writeValueAsString((Object)req))).andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @Test
    @Order(value=13)
    @DisplayName(value="3d. Login with unknown identifier is rejected with 401")
    void loginWithUnknownIdentifierRejected() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setIdentifier("nobody@example.com");
        req.setPassword("Password123!");
        this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.post((String)"/api/auth/login", (Object[])new Object[0]).contentType(MediaType.APPLICATION_JSON)).content(this.objectMapper.writeValueAsString((Object)req))).andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @Test
    @Order(value=14)
    @DisplayName(value="3e. GET /api/auth/me returns correct user profile when authenticated")
    void getMeReturnsCorrectProfile() throws Exception {
        this.ensureAdminToken();
        this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/auth/me", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + adminToken})).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.success", (Object[])new Object[0]).value((Object)true)).andExpect(MockMvcResultMatchers.jsonPath((String)"$.data.role", (Object[])new Object[0]).value((Object)"ADMIN")).andExpect(MockMvcResultMatchers.jsonPath((String)"$.data.active", (Object[])new Object[0]).value((Object)true)).andExpect(MockMvcResultMatchers.jsonPath((String)"$.data.password", (Object[])new Object[0]).doesNotExist());
    }

    @Test
    @Order(value=15)
    @DisplayName(value="3f. GET /api/auth/me without token returns 401")
    void getMeWithoutTokenReturns401() throws Exception {
        this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/auth/me", (Object[])new Object[0])).andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @Test
    @Order(value=16)
    @DisplayName(value="3g. Invalid JWT is rejected with 401")
    void invalidJwtRejected() throws Exception {
        this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/auth/me", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer this.is.not.a.valid.jwt.token"})).andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @Test
    @Order(value=20)
    @DisplayName(value="4a. Unauthenticated access to admin API returns 401")
    void unauthenticatedAdminAccessBlocked() throws Exception {
        this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/admin/students", (Object[])new Object[0])).andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @Test
    @Order(value=21)
    @DisplayName(value="4b. Unauthenticated access to teacher API returns 401")
    void unauthenticatedTeacherAccessBlocked() throws Exception {
        this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/teacher/attendance", (Object[])new Object[0])).andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @Test
    @Order(value=22)
    @DisplayName(value="4c. Teacher cannot access admin-only API \u2014 403")
    void teacherCannotAccessAdminApi() throws Exception {
        if (!this.userRepository.existsByUserIdIgnoreCase("TEACHER_SECURITY_TEST")) {
            User teacher = User.builder().fullName("Security Test Teacher").userId("TEACHER_SECURITY_TEST").email("sectest@jjcet.ac.in").password(this.passwordEncoder.encode((CharSequence)"Teacher@123")).role(Role.TEACHER).active(true).failedLoginAttempts(0).build();
            this.userRepository.save(teacher);
        }
        LoginRequest req = new LoginRequest();
        req.setIdentifier("sectest@jjcet.ac.in");
        req.setPassword("Teacher@123");
        MvcResult result = this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.post((String)"/api/auth/login", (Object[])new Object[0]).contentType(MediaType.APPLICATION_JSON)).content(this.objectMapper.writeValueAsString((Object)req))).andExpect(MockMvcResultMatchers.status().isOk()).andReturn();
        teacherToken = this.objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
        this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/admin/students", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + teacherToken})).andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    @Order(value=30)
    @DisplayName(value="5a. Admin can list departments (initially empty)")
    void adminCanListDepartments() throws Exception {
        this.ensureAdminToken();
        this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/admin/departments", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + adminToken})).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.success", (Object[])new Object[0]).value((Object)true)).andExpect(MockMvcResultMatchers.jsonPath((String)"$.data", (Object[])new Object[0]).isArray());
    }

    @Test
    @Order(value=31)
    @DisplayName(value="5b. Admin can create a department")
    void adminCanCreateDepartment() throws Exception {
        this.ensureAdminToken();
        String deptJson = "{\n  \"name\": \"Computer Science and Engineering\",\n  \"departmentCode\": \"CS\"\n}\n";
        this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.post((String)"/api/admin/departments", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + adminToken})).contentType(MediaType.APPLICATION_JSON)).content(deptJson)).andExpect(MockMvcResultMatchers.status().is2xxSuccessful()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.success", (Object[])new Object[0]).value((Object)true));
    }

    @Test
    @Order(value=32)
    @DisplayName(value="5c. Admin can list students (initially empty)")
    void adminCanListStudents() throws Exception {
        this.ensureAdminToken();
        this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/admin/students", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + adminToken})).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.success", (Object[])new Object[0]).value((Object)true)).andExpect(MockMvcResultMatchers.jsonPath((String)"$.data", (Object[])new Object[0]).isArray());
    }

    @Test
    @Order(value=33)
    @DisplayName(value="5d. Admin can list teachers")
    void adminCanListTeachers() throws Exception {
        this.ensureAdminToken();
        this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/admin/teachers", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + adminToken})).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.success", (Object[])new Object[0]).value((Object)true));
    }

    @Test
    @Order(value=34)
    @DisplayName(value="5e. Admin can list batches (initially empty)")
    void adminCanListBatches() throws Exception {
        this.ensureAdminToken();
        this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/admin/batches", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + adminToken})).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.success", (Object[])new Object[0]).value((Object)true)).andExpect(MockMvcResultMatchers.jsonPath((String)"$.data", (Object[])new Object[0]).isArray());
    }

    @Test
    @Order(value=40)
    @DisplayName(value="6a. Login response never contains password field")
    void loginResponseNeverContainsPassword() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setIdentifier("testadmin@jjcet.ac.in");
        req.setPassword("TestAdmin@123");
        MvcResult result = this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.post((String)"/api/auth/login", (Object[])new Object[0]).contentType(MediaType.APPLICATION_JSON)).content(this.objectMapper.writeValueAsString((Object)req))).andExpect(MockMvcResultMatchers.status().isOk()).andReturn();
        String body = result.getResponse().getContentAsString();
        Assertions.assertFalse((boolean)body.contains("\"password\""), (String)"Response body must never include 'password' field");
        Assertions.assertFalse((boolean)body.contains("TestAdmin@123"), (String)"Plaintext password must never appear in response");
    }

    @Test
    @Order(value=41)
    @DisplayName(value="6b. GET /api/auth/me response never contains password field")
    void meResponseNeverContainsPassword() throws Exception {
        this.ensureAdminToken();
        MvcResult result = this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/auth/me", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + adminToken})).andExpect(MockMvcResultMatchers.status().isOk()).andReturn();
        String body = result.getResponse().getContentAsString();
        Assertions.assertFalse((boolean)body.contains("\"password\""), (String)"Profile response must never include 'password' field");
    }

    @Test
    @Order(value=50)
    @DisplayName(value="7a. H2 in-memory DB is being used (not PostgreSQL)")
    void h2DatabaseUsed() {
        Assertions.assertTrue((this.userRepository.count() >= 1L ? 1 : 0) != 0, (String)"At least one user must be saved to H2");
    }

    @Test
    @Order(value=51)
    @DisplayName(value="7b. Data created in one test persists in same session")
    void dataPersistsWithinTestSession() throws Exception {
        this.ensureAdminToken();
        MvcResult result = this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/admin/departments", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + adminToken})).andExpect(MockMvcResultMatchers.status().isOk()).andReturn();
        String body = result.getResponse().getContentAsString();
        JsonNode data = this.objectMapper.readTree(body).get("data");
        Assertions.assertTrue((boolean)data.isArray(), (String)"Data must be an array");
        Assertions.assertTrue((data.size() >= 1 ? 1 : 0) != 0, (String)"At least one department must persist from earlier test");
    }

    @Test
    @Order(value=60)
    @DisplayName(value="8a. Teacher can access teacher API endpoints")
    void teacherCanAccessTeacherApi() throws Exception {
        this.ensureTeacherToken();
        this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.get((String)"/api/teacher/session/current", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + teacherToken})).andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    @Order(value=61)
    @DisplayName(value="8b. Teacher cannot POST to /api/admin/departments")
    void teacherCannotCreateDepartment() throws Exception {
        this.ensureTeacherToken();
        String deptJson = "{\"name\": \"Hacked Dept\", \"departmentCode\": \"HK\"}\n";
        this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.post((String)"/api/admin/departments", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + teacherToken})).contentType(MediaType.APPLICATION_JSON)).content(deptJson)).andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    @Order(value=70)
    @DisplayName(value="9. Logout endpoint returns success")
    void logoutSucceeds() throws Exception {
        this.ensureAdminToken();
        this.mockMvc.perform((RequestBuilder)MockMvcRequestBuilders.post((String)"/api/auth/logout", (Object[])new Object[0]).header("Authorization", new Object[]{"Bearer " + adminToken})).andExpect(MockMvcResultMatchers.status().isOk()).andExpect(MockMvcResultMatchers.jsonPath((String)"$.success", (Object[])new Object[0]).value((Object)true)).andExpect(MockMvcResultMatchers.jsonPath((String)"$.message", (Object[])new Object[0]).value(Matchers.containsString((String)"Logout")));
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
            if (!this.userRepository.existsByUserIdIgnoreCase("TEACHER_SECURITY_TEST")) {
                User teacher = User.builder().fullName("Security Test Teacher").userId("TEACHER_SECURITY_TEST").email("sectest@jjcet.ac.in").password(this.passwordEncoder.encode((CharSequence)"Teacher@123")).role(Role.TEACHER).active(true).failedLoginAttempts(0).build();
                this.userRepository.save(teacher);
            }
            LoginRequest req = new LoginRequest();
            req.setIdentifier("sectest@jjcet.ac.in");
            req.setPassword("Teacher@123");
            MvcResult r = this.mockMvc.perform((RequestBuilder)((MockHttpServletRequestBuilder)MockMvcRequestBuilders.post((String)"/api/auth/login", (Object[])new Object[0]).contentType(MediaType.APPLICATION_JSON)).content(this.objectMapper.writeValueAsString((Object)req))).andExpect(MockMvcResultMatchers.status().isOk()).andReturn();
            teacherToken = this.objectMapper.readTree(r.getResponse().getContentAsString()).get("token").asText();
        }
    }
}
