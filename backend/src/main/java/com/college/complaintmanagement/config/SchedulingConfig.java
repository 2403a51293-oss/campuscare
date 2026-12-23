package com.college.complaintmanagement.config;

import com.college.complaintmanagement.service.ComplaintService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class SchedulingConfig {

    private static final Logger log = LoggerFactory.getLogger(SchedulingConfig.class);
    private final ComplaintService complaintService;

    public SchedulingConfig(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @Scheduled(fixedDelay = 900_000, initialDelay = 60_000)
    public void checkOverdueComplaints() {
        int marked = complaintService.detectAndMarkOverdue();
        if (marked > 0) {
            log.info("Marked {} complaints as overdue and escalated", marked);
        }
    }

    @Scheduled(cron = "0 0 9,15 * * *")
    public void sendDeadlineReminders() {
        int reminded = complaintService.sendDueSoonReminders();
        if (reminded > 0) {
            log.info("Sent {} deadline reminder notifications", reminded);
        }
    }
}
