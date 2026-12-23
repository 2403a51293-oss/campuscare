package com.college.complaintmanagement.repository;

import com.college.complaintmanagement.entity.Feedback;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    Optional<Feedback> findByComplaintId(Long complaintId);
    boolean existsByComplaintId(Long complaintId);

    @EntityGraph(attributePaths = {"complaint", "complaint.department", "complaint.assignedEmployee", "user"})
    Page<Feedback> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT AVG(f.rating) FROM Feedback f")
    Double findAverageRating();

    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.complaint.assignedEmployee.id = :empId")
    Double findAverageRatingByEmployee(@Param("empId") Long empId);

    long countByComplaintAssignedEmployeeId(Long empId);

    @Query("SELECT f.complaint.department.name, AVG(f.rating), COUNT(f) FROM Feedback f GROUP BY f.complaint.department.name")
    List<Object[]> findAverageRatingByDepartment();

    @EntityGraph(attributePaths = {"complaint", "user"})
    List<Feedback> findByRatingLessThanEqualOrderByCreatedAtDesc(int maxRating);
}
