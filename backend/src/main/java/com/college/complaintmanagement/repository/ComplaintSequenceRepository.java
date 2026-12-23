package com.college.complaintmanagement.repository;

import com.college.complaintmanagement.entity.ComplaintSequence;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ComplaintSequenceRepository extends JpaRepository<ComplaintSequence, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ComplaintSequence s WHERE s.seqYear = :year")
    Optional<ComplaintSequence> findForUpdate(@Param("year") int year);
}
