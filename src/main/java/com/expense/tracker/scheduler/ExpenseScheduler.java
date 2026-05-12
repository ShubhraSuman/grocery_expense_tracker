package com.expense.tracker.scheduler;

import com.expense.tracker.service.GmailReaderService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpenseScheduler {

    private final GmailReaderService gmailReaderService;

    public ExpenseScheduler(GmailReaderService gmailReaderService) {
        this.gmailReaderService = gmailReaderService;
    }

    @Scheduled(fixedRate = 300000)
    public void fetchExpenses() {

        System.out.println("Running scheduled Gmail scan...");

        gmailReaderService.readEmails();
    }
}