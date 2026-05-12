package com.expense.tracker.controller;

import com.expense.tracker.service.GmailReaderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GmailController {

    private final GmailReaderService gmailReaderService;

    public GmailController(GmailReaderService gmailReaderService) {
        this.gmailReaderService = gmailReaderService;
    }

    @GetMapping("/read-emails")
    public String readEmails() {

        gmailReaderService.readEmails();

        return "Emails fetched successfully";
    }
}