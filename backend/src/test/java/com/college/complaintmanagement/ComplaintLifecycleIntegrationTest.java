package com.college.complaintmanagement;

import com.college.complaintmanagement.dto.*;
import com.college.complaintmanagement.entity.*;
import com.college.complaintmanagement.enums.*;
import com.college.complaintmanagement.exception.InvalidOperationException;
import com.college.complaintmanagement.exception.UnauthorizedAccessException;
import com.college.complaintmanagement.repository.*;
import com.college.complaintmanagement.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ComplaintLifecycleIntegrationTest {

    @Autowired private UserService userService;
    @Autowired private DepartmentService departmentService;
    @Autowired private EmployeeService employeeService;
    @Autowired private ComplaintService complaintService;
    @Autowired private FeedbackService feedbackService;
    @Autowired private NotificationService notificationService;
    @Autowired private ReportService reportService;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Test
    void fullEndToEndComplaintLifecyclePersistsAndUpdatesStats() {
        User admin = new User("Test Admin", "test.admin@college.edu", "9000000001",
            passwordEncoder.encode("AdminPass1234!"), Role.ADMIN);
        admin = userRepository.save(admin);

        AcademicDepartment acad = departmentService.createAcademicDepartment("CSIT", "Computer Science & IT", admin);

        DepartmentRequest deptReq = new DepartmentRequest();
        deptReq.setCode("ITTEST");
        deptReq.setName("IT Test Support");
        deptReq.setDefaultSlaHours(24);
        Department dept = departmentService.createDepartment(deptReq, admin);

        ComplaintCategory cat = departmentService.createCategory("Wi-Fi Test", "Network issues", dept.getId(), admin);

        EmployeeCreateRequest empReq = new EmployeeCreateRequest();
        empReq.setEmployeeId("EMP-T-101");
        empReq.setFullName("Test Technician");
        empReq.setEmail("tech.test@college.edu");
        empReq.setMobileNumber("9000000002");
        empReq.setDepartmentId(dept.getId());
        empReq.setDesignation("Network Admin");
        empReq.setPassword("TechPass1234!");
        User emp = employeeService.createEmployee(empReq, admin);

        RegistrationRequest regReq = new RegistrationRequest();
        regReq.setFullName("Test Student");
        regReq.setCollegeId("22CS101");
        regReq.setEmail("student.test@college.edu");
        regReq.setMobileNumber("9000000003");
        regReq.setAcademicDepartmentId(acad.getId());
        regReq.setPassword("StudentPass123!");
        regReq.setConfirmPassword("StudentPass123!");
        User student = userService.registerPublicUser(regReq);
        assertEquals(Role.USER, student.getRole());

        // Duplicate registration must fail
        assertThrows(InvalidOperationException.class, () -> userService.registerPublicUser(regReq));

        // Submit complaint
        ComplaintRequest cReq = new ComplaintRequest();
        cReq.setTitle("Lab Wi-Fi router offline");
        cReq.setCategoryId(cat.getId());
        cReq.setDepartmentId(dept.getId());
        cReq.setPriority(Priority.HIGH);
        cReq.setBuilding("Block A");
        cReq.setRoomNumber("A-102");
        cReq.setExactLocation("West wing ceiling rack");
        cReq.setDescription("The Wi-Fi access point in Lab A-102 has no power light.");
        cReq.setConfirmed(true);

        Complaint complaint = complaintService.submitComplaint(cReq, List.of(), student);
        assertTrue(complaint.getComplaintNumber().startsWith("OCMS-"));
        assertEquals(ComplaintStatus.SUBMITTED, complaint.getStatus());

        // Other user cannot access
        User otherStudent = userRepository.save(new User("Other", "other@college.edu", "9000000009", "hash", Role.USER));
        assertThrows(UnauthorizedAccessException.class, () -> complaintService.getAuthorizedComplaint(complaint.getId(), otherStudent));

        // Admin reviews & assigns
        complaintService.markUnderReview(complaint.getId(), admin, "Verified");
        AssignmentRequest aReq = new AssignmentRequest();
        aReq.setDepartmentId(dept.getId());
        aReq.setEmployeeId(emp.getId());
        aReq.setPriority(Priority.URGENT);
        aReq.setRemarks("Handle immediately");
        complaintService.assignComplaint(complaint.getId(), aReq, admin);

        assertTrue(notificationService.unreadCount(emp.getId()) > 0);

        // Employee starts, updates progress, and resolves
        complaintService.acceptAndStartWork(complaint.getId(), emp, "On my way");
        complaintService.addProgressUpdate(complaint.getId(), emp, "Replaced faulty PoE injector");

        ResolutionRequest resReq = new ResolutionRequest();
        resReq.setResolutionRemarks("Replaced PoE injector and verified Wi-Fi connectivity.");
        complaintService.resolveComplaint(complaint.getId(), resReq, List.of(), emp);

        // Student confirms & submits feedback
        complaintService.confirmResolutionAndClose(complaint.getId(), student);
        FeedbackRequest fbReq = new FeedbackRequest();
        fbReq.setRating(5);
        fbReq.setComments("Very fast resolution!");
        fbReq.setSatisfied(true);
        Feedback fb = feedbackService.submitFeedback(complaint.getId(), fbReq, student);

        assertEquals(5, fb.getRating());
        assertEquals(ComplaintStatus.CLOSED, complaintService.getAuthorizedComplaint(complaint.getId(), student).getStatus());
        assertTrue(reportService.getAdminDashboardSummary().getTotalComplaints() >= 1);
    }

    @Test
    void rejectionReassignmentAndReopeningWorkflowsWork() {
        User admin = userRepository.save(new User("Admin2", "admin2@college.edu", "9000000010",
            passwordEncoder.encode("AdminPass1234!"), Role.ADMIN));
        AcademicDepartment acad = departmentService.createAcademicDepartment("ECE2", "ECE Dept", admin);

        DepartmentRequest dReq = new DepartmentRequest();
        dReq.setCode("MAINT2");
        dReq.setName("Maintenance 2");
        dReq.setDefaultSlaHours(48);
        Department dept = departmentService.createDepartment(dReq, admin);
        ComplaintCategory cat = departmentService.createCategory("Plumbing 2", "Pipes", dept.getId(), admin);

        EmployeeCreateRequest e1Req = new EmployeeCreateRequest();
        e1Req.setEmployeeId("EMP-M1"); e1Req.setFullName("Emp One"); e1Req.setEmail("emp1@college.edu");
        e1Req.setMobileNumber("9000000011"); e1Req.setDepartmentId(dept.getId()); e1Req.setDesignation("Plumber");
        e1Req.setPassword("EmpPass1234!");
        User emp1 = employeeService.createEmployee(e1Req, admin);

        EmployeeCreateRequest e2Req = new EmployeeCreateRequest();
        e2Req.setEmployeeId("EMP-M2"); e2Req.setFullName("Emp Two"); e2Req.setEmail("emp2@college.edu");
        e2Req.setMobileNumber("9000000012"); e2Req.setDepartmentId(dept.getId()); e2Req.setDesignation("Sr Plumber");
        e2Req.setPassword("EmpPass1234!");
        User emp2 = employeeService.createEmployee(e2Req, admin);

        RegistrationRequest rReq = new RegistrationRequest();
        rReq.setFullName("Stu Two"); rReq.setCollegeId("22EC202"); rReq.setEmail("stu2@college.edu");
        rReq.setMobileNumber("9000000013"); rReq.setAcademicDepartmentId(acad.getId());
        rReq.setPassword("StuPass1234!"); rReq.setConfirmPassword("StuPass1234!");
        User stu = userService.registerPublicUser(rReq);

        ComplaintRequest c1Req = new ComplaintRequest();
        c1Req.setTitle("Duplicate / invalid request"); c1Req.setCategoryId(cat.getId());
        c1Req.setDepartmentId(dept.getId()); c1Req.setPriority(Priority.LOW);
        c1Req.setBuilding("Hostel A"); c1Req.setExactLocation("Room 10");
        c1Req.setDescription("Testing rejection workflow with sufficient description length.");
        c1Req.setConfirmed(true);
        Complaint c1 = complaintService.submitComplaint(c1Req, List.of(), stu);
        complaintService.rejectComplaint(c1.getId(), "Duplicate submission", admin);
        assertEquals(ComplaintStatus.REJECTED, complaintService.getAuthorizedComplaint(c1.getId(), stu).getStatus());

        ComplaintRequest c2Req = new ComplaintRequest();
        c2Req.setTitle("Leaking washroom tap"); c2Req.setCategoryId(cat.getId());
        c2Req.setDepartmentId(dept.getId()); c2Req.setPriority(Priority.MEDIUM);
        c2Req.setBuilding("Hostel A"); c2Req.setExactLocation("2nd floor washroom");
        c2Req.setDescription("Tap has been leaking continuously for two days.");
        c2Req.setConfirmed(true);
        Complaint c2 = complaintService.submitComplaint(c2Req, List.of(), stu);

        AssignmentRequest a1 = new AssignmentRequest();
        a1.setDepartmentId(dept.getId()); a1.setEmployeeId(emp1.getId());
        complaintService.assignComplaint(c2.getId(), a1, admin);
        complaintService.acceptAndStartWork(c2.getId(), emp1, "Working");
        ResolutionRequest res1 = new ResolutionRequest();
        res1.setResolutionRemarks("Tightened valve and stopped leak.");
        complaintService.resolveComplaint(c2.getId(), res1, List.of(), emp1);

        // Reopen and reassign to emp2
        complaintService.reopenComplaint(c2.getId(), stu, "Tap started leaking again after 1 hour.");
        assertEquals(ComplaintStatus.REOPENED, complaintService.getAuthorizedComplaint(c2.getId(), stu).getStatus());

        AssignmentRequest a2 = new AssignmentRequest();
        a2.setDepartmentId(dept.getId()); a2.setEmployeeId(emp2.getId());
        complaintService.assignComplaint(c2.getId(), a2, admin);
        assertEquals(emp2.getId(), complaintService.getAuthorizedComplaint(c2.getId(), admin).getAssignedEmployee().getId());
    }
}
