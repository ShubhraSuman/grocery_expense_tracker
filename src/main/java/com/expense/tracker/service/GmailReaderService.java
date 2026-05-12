package com.expense.tracker.service;

import com.expense.tracker.config.GmailConfig;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.ListMessagesResponse;
import com.google.api.services.gmail.model.Message;
import org.springframework.stereotype.Service;
import com.expense.tracker.entity.Expense;
import com.expense.tracker.repository.ExpenseRepository;

import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import java.util.List;

@Service
public class GmailReaderService {
    private final ExpenseRepository expenseRepository;

    public GmailReaderService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public void readEmails() {

        try {

            System.out.println("STEP 1");

            Gmail service = GmailConfig.getGmailService();

            System.out.println("STEP 2");

            ListMessagesResponse response =
                    service.users().messages()
                            .list("me")
                            .setMaxResults(2000L)
                            .execute();

            System.out.println("STEP 3");

            List<Message> messages = response.getMessages();

            if (messages == null || messages.isEmpty()) {
                System.out.println("No messages found.");
                return;
            }

            for (Message message : messages) {

                System.out.println("Fetching message");

                Message fullMessage = service.users()
                        .messages()
                        .get("me", message.getId())
                        .execute();

                System.out.println("Message fetched");

                String snippet = fullMessage.getSnippet();

                System.out.println("====================");
                System.out.println(snippet);

                String lowerSnippet = snippet.toLowerCase();

                String merchant = null;

                if (lowerSnippet.contains("swiggy")) {
                    merchant = "Swiggy";
                }
                else if (lowerSnippet.contains("blinkit")) {
                    merchant = "Blinkit";
                }
                else if (lowerSnippet.contains("zepto")) {
                    merchant = "Zepto";
                }
                else if (lowerSnippet.contains("instamart")) {
                    merchant = "Instamart";
                }
                else if (lowerSnippet.contains("bigbasket")) {
                    merchant = "BigBasket";
                } else if (lowerSnippet.contains("flipkart")) {
                    merchant = "Flipkart";
                }

                Pattern pattern =
                        Pattern.compile("Rs\\.\\s?(\\d+(\\.\\d+)?)");

                Matcher matcher = pattern.matcher(snippet);

                Double amount = null;

                if (matcher.find()) {
                    amount = Double.parseDouble(matcher.group(1));
                }

                if (merchant != null && amount != null) {

                    String gmailMessageId = message.getId();

                    boolean alreadyExists =
                            expenseRepository.existsByGmailMessageId(gmailMessageId);

                    if (alreadyExists) {

                        System.out.println("Duplicate email skipped");

                        continue;
                    }

                    System.out.println("============ EXPENSE FOUND ============");
                    System.out.println("Merchant: " + merchant);
                    System.out.println("Amount: " + amount);

                    Expense expense = new Expense();

                    expense.setMerchant(merchant);
                    expense.setAmount(amount);
                    expense.setCategory("Auto Imported");
                    expense.setNotes("Imported from Gmail");
                    expense.setCreatedAt(LocalDateTime.now());

                    expense.setGmailMessageId(gmailMessageId);

                    expenseRepository.save(expense);

                    System.out.println("Expense saved to DB");
                }
            }

            System.out.println("DONE");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}