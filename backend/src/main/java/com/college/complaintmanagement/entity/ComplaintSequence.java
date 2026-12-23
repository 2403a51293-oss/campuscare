package com.college.complaintmanagement.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "complaint_sequences")
public class ComplaintSequence {

    @Id
    @Column(name = "seq_year")
    private int seqYear;

    @Column(name = "last_number", nullable = false)
    private long lastNumber;

    protected ComplaintSequence() {}

    public ComplaintSequence(int seqYear, long lastNumber) {
        this.seqYear = seqYear;
        this.lastNumber = lastNumber;
    }

    public int getSeqYear() { return seqYear; }
    public long getLastNumber() { return lastNumber; }
    public void setLastNumber(long lastNumber) { this.lastNumber = lastNumber; }
}
