package com.college.complaintmanagement.util;

import com.college.complaintmanagement.entity.ComplaintSequence;
import com.college.complaintmanagement.repository.ComplaintSequenceRepository;
import java.time.Year;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ComplaintNumberGenerator {

    private final ComplaintSequenceRepository sequenceRepository;

    public ComplaintNumberGenerator(ComplaintSequenceRepository sequenceRepository) {
        this.sequenceRepository = sequenceRepository;
    }

    /**
     * Generates a concurrency-safe unique complaint reference number: OCMS-YYYY-NNNNNN.
     */
    @Transactional
    public String nextNumber() {
        int currentYear = Year.now().getValue();
        ComplaintSequence seq = sequenceRepository.findForUpdate(currentYear)
            .orElseGet(() -> sequenceRepository.save(new ComplaintSequence(currentYear, 0L)));
        long next = seq.getLastNumber() + 1;
        seq.setLastNumber(next);
        sequenceRepository.save(seq);
        return String.format("OCMS-%d-%06d", currentYear, next);
    }
}
