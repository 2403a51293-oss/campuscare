package com.college.complaintmanagement.config;

import com.college.complaintmanagement.entity.AcademicDepartment;
import com.college.complaintmanagement.entity.ApplicationSetting;
import com.college.complaintmanagement.entity.ComplaintCategory;
import com.college.complaintmanagement.entity.Department;
import com.college.complaintmanagement.repository.AcademicDepartmentRepository;
import com.college.complaintmanagement.repository.ApplicationSettingRepository;
import com.college.complaintmanagement.repository.ComplaintCategoryRepository;
import com.college.complaintmanagement.repository.DepartmentRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(2)
public class DevDataSeeder implements CommandLineRunner {

    private final AcademicDepartmentRepository academicDeptRepo;
    private final DepartmentRepository deptRepo;
    private final ComplaintCategoryRepository categoryRepo;
    private final ApplicationSettingRepository settingRepo;

    public DevDataSeeder(AcademicDepartmentRepository academicDeptRepo,
                         DepartmentRepository deptRepo,
                         ComplaintCategoryRepository categoryRepo,
                         ApplicationSettingRepository settingRepo) {
        this.academicDeptRepo = academicDeptRepo;
        this.deptRepo = deptRepo;
        this.categoryRepo = categoryRepo;
        this.settingRepo = settingRepo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedReferenceData();
    }

    private void seedReferenceData() {
        if (academicDeptRepo.count() == 0) {
            academicDeptRepo.saveAll(List.of(
                new AcademicDepartment("CSE", "Computer Science & Engineering"),
                new AcademicDepartment("ECE", "Electronics & Communication Engineering"),
                new AcademicDepartment("EEE", "Electrical & Electronics Engineering"),
                new AcademicDepartment("MECH", "Mechanical Engineering"),
                new AcademicDepartment("CIVIL", "Civil Engineering"),
                new AcademicDepartment("IT", "Information Technology"),
                new AcademicDepartment("MBA", "Master of Business Administration"),
                new AcademicDepartment("MCA", "Master of Computer Applications")
            ));
        }

        if (deptRepo.count() == 0) {
            deptRepo.saveAll(List.of(
                new Department("ELEC", "Electrical Maintenance", "Power, lighting, fans, AC, and electrical fixtures", 48),
                new Department("CIVIL", "Civil Maintenance", "Plumbing, carpentry, furniture, and building repairs", 72),
                new Department("IT", "IT Support", "Wi-Fi, campus network, computer labs, and projectors", 24),
                new Department("HOSTEL", "Hostel Administration", "Hostel rooms, water supply, and residential facilities", 48),
                new Department("TRANS", "Transport Department", "College buses, routes, and parking facilities", 48),
                new Department("LIB", "Library Department", "Library books, reading rooms, and digital resources", 72),
                new Department("ACAD", "Academic Department", "Timetables, exams, and academic records", 72),
                new Department("ADMIN", "Administration", "Certificates, fees, ID cards, and general administration", 72),
                new Department("HOUSE", "Housekeeping", "Campus sanitation, waste management, and cleanliness", 24),
                new Department("SEC", "Security", "Campus safety, gate access, and CCTV", 12),
                new Department("CANT", "Canteen Management", "Food quality, hygiene, and canteen facilities", 24)
            ));
        }

        if (categoryRepo.count() == 0) {
            Department elec = deptRepo.findByCodeIgnoreCase("ELEC").orElse(null);
            Department civil = deptRepo.findByCodeIgnoreCase("CIVIL").orElse(null);
            Department it = deptRepo.findByCodeIgnoreCase("IT").orElse(null);
            Department hostel = deptRepo.findByCodeIgnoreCase("HOSTEL").orElse(null);
            Department trans = deptRepo.findByCodeIgnoreCase("TRANS").orElse(null);
            Department lib = deptRepo.findByCodeIgnoreCase("LIB").orElse(null);
            Department acad = deptRepo.findByCodeIgnoreCase("ACAD").orElse(null);
            Department admin = deptRepo.findByCodeIgnoreCase("ADMIN").orElse(null);
            Department house = deptRepo.findByCodeIgnoreCase("HOUSE").orElse(null);
            Department sec = deptRepo.findByCodeIgnoreCase("SEC").orElse(null);
            Department cant = deptRepo.findByCodeIgnoreCase("CANT").orElse(null);

            categoryRepo.saveAll(List.of(
                new ComplaintCategory("Electrical Issues", "Power outages, faulty wiring, fans, lights, AC", elec),
                new ComplaintCategory("Plumbing", "Leaking pipes, taps, drainage, washroom fittings", civil),
                new ComplaintCategory("Classroom Maintenance", "Desks, chairs, boards, doors, windows", civil),
                new ComplaintCategory("Hostel Maintenance", "Hostel room repairs, electricity, beds, lockers", hostel),
                new ComplaintCategory("Wi-Fi and Internet", "Campus Wi-Fi connectivity, speed, LAN ports", it),
                new ComplaintCategory("Computer Laboratory", "Lab PCs, software, projectors, printers", it),
                new ComplaintCategory("Library", "Book availability, reading hall, e-library access", lib),
                new ComplaintCategory("Transportation", "College bus timing, route, pass issues", trans),
                new ComplaintCategory("Canteen", "Food hygiene, pricing, seating, drinking water", cant),
                new ComplaintCategory("Sanitation", "Restroom cleaning, campus garbage, hygiene", house),
                new ComplaintCategory("Water Supply", "Drinking water coolers, overhead tanks", hostel),
                new ComplaintCategory("Security", "Gate security, ID verification, parking, CCTV", sec),
                new ComplaintCategory("Academic Issues", "Timetable clashes, lab schedules, exam seating", acad),
                new ComplaintCategory("Administration", "Certificates, bonafide, fee receipts, ID cards", admin),
                new ComplaintCategory("Other", "General campus grievances", admin)
            ));
        }

        if (settingRepo.count() == 0) {
            settingRepo.saveAll(List.of(
                new ApplicationSetting("portal.name", "CampusCare Grievance Portal", "Institution portal display name"),
                new ApplicationSetting("portal.support.email", "grievance@college.edu", "Institutional support contact email"),
                new ApplicationSetting("sla.default.hours", "72", "Default complaint resolution SLA in hours")
            ));
        }
    }
}
