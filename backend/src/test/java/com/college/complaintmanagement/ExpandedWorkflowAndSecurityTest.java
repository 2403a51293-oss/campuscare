package com.college.complaintmanagement;

import com.college.complaintmanagement.dto.AssignmentRequest;
import com.college.complaintmanagement.dto.ComplaintRequest;
import com.college.complaintmanagement.dto.DepartmentRequest;
import com.college.complaintmanagement.dto.EmployeeCreateRequest;
import com.college.complaintmanagement.dto.RegistrationRequest;
import com.college.complaintmanagement.dto.ResolutionRequest;
import com.college.complaintmanagement.entity.AcademicDepartment;
import com.college.complaintmanagement.entity.Complaint;
import com.college.complaintmanagement.entity.ComplaintCategory;
import com.college.complaintmanagement.entity.Department;
import com.college.complaintmanagement.entity.User;
import com.college.complaintmanagement.enums.AccountStatus;
import com.college.complaintmanagement.enums.ComplaintStatus;
import com.college.complaintmanagement.enums.Priority;
import com.college.complaintmanagement.enums.Role;
import com.college.complaintmanagement.exception.InvalidOperationException;
import com.college.complaintmanagement.repository.ComplaintRepository;
import com.college.complaintmanagement.repository.UserRepository;
import com.college.complaintmanagement.service.ComplaintService;
import com.college.complaintmanagement.service.DepartmentService;
import com.college.complaintmanagement.service.EmployeeService;
import com.college.complaintmanagement.service.UserService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ExpandedWorkflowAndSecurityTest {

    @Autowired private UserService userService;
    @Autowired private DepartmentService departmentService;
    @Autowired private EmployeeService employeeService;
    @Autowired private ComplaintService complaintService;
    @Autowired private UserRepository userRepository;
    @Autowired private ComplaintRepository complaintRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private MockMvc mockMvc;

    private User createAdmin(String email) {
        return userRepository.save(new User("Test Admin", email, "9000000099",
            passwordEncoder.encode("AdminPass1234!"), Role.ADMIN));
    }

    private User registerStudent(String email, String collegeId, Long acadId) {
        RegistrationRequest req = new RegistrationRequest();
        req.setFullName("Student User");
        req.setCollegeId(collegeId);
        req.setEmail(email);
        req.setMobileNumber("9876543210");
        req.setAcademicDepartmentId(acadId);
        req.setPassword("StudentPass123!");
        req.setConfirmPassword("StudentPass123!");
        return userService.registerPublicUser(req);
    }

    private User createEmployee(String empId, String email, Long deptId, User admin) {
        EmployeeCreateRequest req = new EmployeeCreateRequest();
        req.setEmployeeId(empId);
        req.setFullName("Staff " + empId);
        req.setEmail(email);
        req.setMobileNumber("9000000011");
        req.setDepartmentId(deptId);
        req.setDesignation("Engineer");
        req.setPassword("StaffPass123!");
        return employeeService.createEmployee(req, admin);
    }

    @Test
    void reopenAndReassignWorkflowPreservesHistory() {
        User admin = createAdmin("exp.admin1@college.edu");
        AcademicDepartment acad = departmentService.createAcademicDepartment("EXP1", "Computer Science", admin);
        DepartmentRequest dReq = new DepartmentRequest();
        dReq.setCode("EXPDEPT1");
        dReq.setName("Exp IT Support");
        dReq.setDefaultSlaHours(24);
        Department dept = departmentService.createDepartment(dReq, admin);
        ComplaintCategory cat = departmentService.createCategory("Exp Wi-Fi", "Network", dept.getId(), admin);
        User empA = createEmployee("EXP-A", "exp.a@college.edu", dept.getId(), admin);
        User empB = createEmployee("EXP-B", "exp.b@college.edu", dept.getId(), admin);
        User student = registerStudent("exp.stu1@college.edu", "EXP22CS01", acad.getId());

        ComplaintRequest cReq = new ComplaintRequest();
        cReq.setTitle("Router outage in Lab 2");
        cReq.setCategoryId(cat.getId());
        cReq.setDepartmentId(dept.getId());
        cReq.setPriority(Priority.HIGH);
        cReq.setBuilding("Block A");
        cReq.setRoomNumber("A-202");
        cReq.setExactLocation("North Rack");
        cReq.setDescription("Switch and router lost power repeatedly during lab hours.");
        cReq.setConfirmed(true);
        Complaint c = complaintService.submitComplaint(cReq, List.of(), student);

        AssignmentRequest assignA = new AssignmentRequest();
        assignA.setDepartmentId(dept.getId());
        assignA.setEmployeeId(empA.getId());
        assignA.setPriority(Priority.HIGH);
        complaintService.assignComplaint(c.getId(), assignA, admin);

        complaintService.acceptAndStartWork(c.getId(), empA, "Starting repair");
        ResolutionRequest resReq = new ResolutionRequest();
        resReq.setResolutionRemarks("Reset switch and tested port.");
        complaintService.resolveComplaint(c.getId(), resReq, List.of(), empA);

        complaintService.reopenComplaint(c.getId(), student, "Issue recurred after 10 minutes");
        Complaint reopened = complaintRepository.findById(c.getId()).orElseThrow();
        assertEquals(ComplaintStatus.REOPENED, reopened.getStatus());

        AssignmentRequest assignB = new AssignmentRequest();
        assignB.setDepartmentId(dept.getId());
        assignB.setEmployeeId(empB.getId());
        assignB.setPriority(Priority.URGENT);
        complaintService.assignComplaint(c.getId(), assignB, admin);

        complaintService.acceptAndStartWork(c.getId(), empB, "Replacing hardware");
        ResolutionRequest resReq2 = new ResolutionRequest();
        resReq2.setResolutionRemarks("Replaced defective switch hardware and verified load.");
        complaintService.resolveComplaint(c.getId(), resReq2, List.of(), empB);
        complaintService.confirmResolutionAndClose(c.getId(), student);

        Complaint finalC = complaintRepository.findById(c.getId()).orElseThrow();
        assertEquals(ComplaintStatus.CLOSED, finalC.getStatus());
        assertEquals(2, complaintService.getAssignments(c.getId()).size());
        assertTrue(complaintService.getHistory(c.getId()).size() >= 6);
    }

    @Test
    void rejectComplaintRequiresReasonAndMarksRejected() {
        User admin = createAdmin("exp.admin2@college.edu");
        AcademicDepartment acad = departmentService.createAcademicDepartment("EXP2", "Mechanical", admin);
        DepartmentRequest dReq = new DepartmentRequest();
        dReq.setCode("EXPDEPT2");
        dReq.setName("Exp Civil");
        dReq.setDefaultSlaHours(48);
        Department dept = departmentService.createDepartment(dReq, admin);
        ComplaintCategory cat = departmentService.createCategory("Exp Plumbing", "Pipes", dept.getId(), admin);
        User student = registerStudent("exp.stu2@college.edu", "EXP22ME02", acad.getId());

        ComplaintRequest cReq = new ComplaintRequest();
        cReq.setTitle("Test invalid complaint");
        cReq.setCategoryId(cat.getId());
        cReq.setDepartmentId(dept.getId());
        cReq.setPriority(Priority.LOW);
        cReq.setBuilding("Block B");
        cReq.setRoomNumber("B-101");
        cReq.setExactLocation("Hallway");
        cReq.setDescription("Duplicate test entry for rejection validation coverage.");
        cReq.setConfirmed(true);
        Complaint c = complaintService.submitComplaint(cReq, List.of(), student);

        assertThrows(InvalidOperationException.class,
            () -> complaintService.rejectComplaint(c.getId(), "   ", admin));

        complaintService.rejectComplaint(c.getId(), "Duplicate of existing open ticket.", admin);
        Complaint rejected = complaintRepository.findById(c.getId()).orElseThrow();
        assertEquals(ComplaintStatus.REJECTED, rejected.getStatus());
    }

    @Test
    void overdueDetectionMarksPastDeadlineComplaints() {
        User admin = createAdmin("exp.admin3@college.edu");
        AcademicDepartment acad = departmentService.createAcademicDepartment("EXP3", "ECE", admin);
        DepartmentRequest dReq = new DepartmentRequest();
        dReq.setCode("EXPDEPT3");
        dReq.setName("Exp Electrical");
        dReq.setDefaultSlaHours(24);
        Department dept = departmentService.createDepartment(dReq, admin);
        ComplaintCategory cat = departmentService.createCategory("Exp Power", "Outage", dept.getId(), admin);
        User student = registerStudent("exp.stu3@college.edu", "EXP22EC03", acad.getId());

        ComplaintRequest cReq = new ComplaintRequest();
        cReq.setTitle("Overdue SLA Test Case");
        cReq.setCategoryId(cat.getId());
        cReq.setDepartmentId(dept.getId());
        cReq.setPriority(Priority.HIGH);
        cReq.setBuilding("Block C");
        cReq.setRoomNumber("C-303");
        cReq.setExactLocation("Main Panel");
        cReq.setDescription("Testing automated overdue detection scheduler logic.");
        cReq.setConfirmed(true);
        Complaint c = complaintService.submitComplaint(cReq, List.of(), student);
        c.setExpectedResolutionDate(LocalDateTime.now().minusHours(5));
        complaintRepository.saveAndFlush(c);

        int marked = complaintService.detectAndMarkOverdue();
        assertTrue(marked >= 1);
        assertTrue(complaintRepository.findById(c.getId()).orElseThrow().isOverdue());
    }

    @Test
    void passwordRecoveryTokenWorksAndRejectsInvalidOrReusedToken() {
        User admin = createAdmin("exp.admin4@college.edu");
        AcademicDepartment acad = departmentService.createAcademicDepartment("EXP4", "Civil", admin);
        User student = registerStudent("exp.stu4@college.edu", "EXP22CE04", acad.getId());

        String code = userService.issuePasswordResetToken(student.getId(), admin);
        assertNotNull(code);
        assertEquals(8, code.length());

        assertThrows(InvalidOperationException.class,
            () -> userService.resetPasswordWithToken(student.getEmail(), "00000000", "NewPass@123", "NewPass@123"));

        userService.resetPasswordWithToken(student.getEmail(), code, "NewPass@123", "NewPass@123");
        User updated = userRepository.findById(student.getId()).orElseThrow();
        assertTrue(passwordEncoder.matches("NewPass@123", updated.getPasswordHash()));

        // Reusing same token must fail
        assertThrows(InvalidOperationException.class,
            () -> userService.resetPasswordWithToken(student.getEmail(), code, "Another@123", "Another@123"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void employeePerformanceMetricsHandleZeroAndMultipleCases() {
        User admin = createAdmin("exp.admin5@college.edu");
        AcademicDepartment acad = departmentService.createAcademicDepartment("EXP5", "IT", admin);
        DepartmentRequest dReq = new DepartmentRequest();
        dReq.setCode("EXPDEPT5");
        dReq.setName("Exp Perf Dept");
        dReq.setDefaultSlaHours(48);
        Department dept = departmentService.createDepartment(dReq, admin);
        ComplaintCategory cat = departmentService.createCategory("Exp Perf Cat", "General", dept.getId(), admin);
        User empZero = createEmployee("EXP-Z", "exp.zero@college.edu", dept.getId(), admin);
        User empBusy = createEmployee("EXP-B2", "exp.busy@college.edu", dept.getId(), admin);
        User student = registerStudent("exp.stu5@college.edu", "EXP22IT05", acad.getId());

        Map<String, Object> zeroMetrics = employeeService.getPerformanceMetrics(empZero.getId());
        assertEquals("Pending Cases", zeroMetrics.get("slaBadge"));
        assertEquals(0.0, (Double) zeroMetrics.get("slaRate"));

        ComplaintRequest cReq = new ComplaintRequest();
        cReq.setTitle("Perf SLA Ticket");
        cReq.setCategoryId(cat.getId());
        cReq.setDepartmentId(dept.getId());
        cReq.setPriority(Priority.URGENT);
        cReq.setBuilding("Block D");
        cReq.setRoomNumber("D-101");
        cReq.setExactLocation("Server Room");
        cReq.setDescription("Testing employee performance SLA scorecard calculations.");
        cReq.setConfirmed(true);
        Complaint c = complaintService.submitComplaint(cReq, List.of(), student);

        AssignmentRequest assign = new AssignmentRequest();
        assign.setDepartmentId(dept.getId());
        assign.setEmployeeId(empBusy.getId());
        assign.setPriority(Priority.URGENT);
        complaintService.assignComplaint(c.getId(), assign, admin);
        complaintService.acceptAndStartWork(c.getId(), empBusy, "Working");
        ResolutionRequest res = new ResolutionRequest();
        res.setResolutionRemarks("Resolved within SLA window.");
        complaintService.resolveComplaint(c.getId(), res, List.of(), empBusy);

        Map<String, Object> busyMetrics = employeeService.getPerformanceMetrics(empBusy.getId());
        assertEquals(100.0, (Double) busyMetrics.get("slaRate"));
        assertEquals("Top Quartile SLA", busyMetrics.get("slaBadge"));
        List<Map<String, Object>> prioritySla = (List<Map<String, Object>>) busyMetrics.get("prioritySla");
        assertEquals(4, prioritySla.size());
    }

    @Test
    void disabledUserCannotLogin() throws Exception {
        User admin = createAdmin("exp.admin6@college.edu");
        AcademicDepartment acad = departmentService.createAcademicDepartment("EXP6", "EEE", admin);
        User student = registerStudent("exp.stu6@college.edu", "EXP22EE06", acad.getId());
        userService.updateAccountStatus(student.getId(), AccountStatus.INACTIVE, admin);

        mockMvc.perform(post("/login")
                .param("username", student.getEmail())
                .param("password", "StudentPass123!")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?error=disabled"));
    }

    @Test
    void accountLocksAfterFiveFailedLoginAttempts() throws Exception {
        User admin = createAdmin("exp.admin7@college.edu");
        AcademicDepartment acad = departmentService.createAcademicDepartment("EXP7", "CSE", admin);
        User student = registerStudent("exp.stu7@college.edu", "EXP22CS07", acad.getId());

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/login")
                    .param("username", student.getEmail())
                    .param("password", "WrongPass!")
                    .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=invalid"));
        }

        // 6th attempt (even with valid password) must be blocked as locked
        mockMvc.perform(post("/login")
                .param("username", student.getEmail())
                .param("password", "StudentPass123!")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?error=locked"));
    }

    @Test
    void savedRequestRedirectsStudentToIntendedPageAndProtectsRoleRoutes() throws Exception {
        User admin = createAdmin("exp.admin8@college.edu");
        AcademicDepartment acad = departmentService.createAcademicDepartment("EXP8", "CSE", admin);
        User student = registerStudent("exp.stu8@college.edu", "EXP22CS08", acad.getId());

        // Student clicks Submit Complaint while unauthenticated -> logs in -> lands on /user/complaints/new
        var mvcRes1 = mockMvc.perform(get("/user/complaints/new"))
            .andExpect(status().is3xxRedirection())
            .andReturn();
        var session1 = (org.springframework.mock.web.MockHttpSession) mvcRes1.getRequest().getSession();
        mockMvc.perform(post("/login")
                .session(session1)
                .param("username", student.getEmail())
                .param("password", "StudentPass123!")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/user/complaints/new"));

        // Student clicks Track Complaint while unauthenticated -> logs in -> lands on /user/track
        var mvcRes2 = mockMvc.perform(get("/user/track"))
            .andExpect(status().is3xxRedirection())
            .andReturn();
        var session2 = (org.springframework.mock.web.MockHttpSession) mvcRes2.getRequest().getSession();
        mockMvc.perform(post("/login")
                .session(session2)
                .param("username", student.getEmail())
                .param("password", "StudentPass123!")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/user/track"));

        // Admin tries /user/complaints/new while unauthenticated -> logs in -> falls back to /admin/dashboard
        var mvcRes3 = mockMvc.perform(get("/user/complaints/new"))
            .andExpect(status().is3xxRedirection())
            .andReturn();
        var session3 = (org.springframework.mock.web.MockHttpSession) mvcRes3.getRequest().getSession();
        mockMvc.perform(post("/login")
                .session(session3)
                .param("username", admin.getEmail())
                .param("password", "AdminPass1234!")
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/dashboard"));
    }
}
