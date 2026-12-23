package com.college.complaintmanagement.repository;

import com.college.complaintmanagement.entity.ComplaintCategory;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintCategoryRepository extends JpaRepository<ComplaintCategory, Long> {
    @EntityGraph(attributePaths = {"defaultDepartment"})
    List<ComplaintCategory> findByActiveTrueOrderByNameAsc();

    @EntityGraph(attributePaths = {"defaultDepartment"})
    List<ComplaintCategory> findAllByOrderByNameAsc();

    Optional<ComplaintCategory> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}
