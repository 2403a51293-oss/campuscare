package com.college.complaintmanagement;

import com.college.complaintmanagement.entity.AcademicDepartment;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.enums.Role;
import com.college.complaintmanagement.repository.AcademicDepartmentRepository;
import com.college.complaintmanagement.repository.UserRepository;
import com.college.complaintmanagement.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityAndWorkflowMockMvcTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private AcademicDepartmentRepository academicDeptRepo;
    @Autowired private PasswordEncoder passwordEncoder;

    @Test
    void publicPagesAreAccessible() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCannotAccessAdminOrEmployeeRoutes() throws Exception {
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
        mockMvc.perform(get("/employee/dashboard")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void employeeCannotAccessAdminOrUserRoutes() throws Exception {
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
        mockMvc.perform(get("/user/dashboard")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void postWithoutOrInvalidCsrfIsRejected() throws Exception {
        mockMvc.perform(post("/user/complaints").with(csrf().useInvalidToken()).param("title", "Test"))
            .andExpect(status().isForbidden());

        mockMvc.perform(post("/user/complaints").param("title", "Test"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?expired"));
    }

    @Test
    void authenticatedUserCanOpenDashboardAndSubmitWithCsrf() throws Exception {
        AcademicDepartment dept = academicDeptRepo.save(new AcademicDepartment("MOCKCS", "Mock CS"));
        User u = new User("Mock Student", "mock.student@college.edu", "9123456780",
            passwordEncoder.encode("Password123!"), Role.USER);
        u.setCollegeId("MOCK2026");
        u.setAcademicDepartment(dept);
        u = userRepository.save(u);

        CustomUserDetails principal = new CustomUserDetails(u);

        mockMvc.perform(get("/user/dashboard").with(user(principal)))
            .andExpect(status().isOk());

        mockMvc.perform(post("/user/complaints").with(user(principal)).with(csrf()))
            .andExpect(status().isOk());
    }
}
