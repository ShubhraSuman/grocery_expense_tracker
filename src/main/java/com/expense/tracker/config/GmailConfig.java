package com.expense.tracker.config;

import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.GmailScopes;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Collections;

public class GmailConfig {

    private static final String APPLICATION_NAME = "Expense Tracker";

    public static Gmail getGmailService() throws Exception {

        NetHttpTransport httpTransport =
                GoogleNetHttpTransport.newTrustedTransport();

        InputStream in = GmailConfig.class
                .getResourceAsStream("/credentials.json");

        GoogleClientSecrets clientSecrets =
                GoogleClientSecrets.load(
                        GsonFactory.getDefaultInstance(),
                        new InputStreamReader(in)
                );

        GoogleAuthorizationCodeFlow flow =
                new GoogleAuthorizationCodeFlow.Builder(
                        httpTransport,
                        GsonFactory.getDefaultInstance(),
                        clientSecrets,
                        Collections.singleton(GmailScopes.GMAIL_READONLY)
                )
                        .setDataStoreFactory(
                                new FileDataStoreFactory(
                                        new java.io.File("tokens")
                                )
                        )
                        .setAccessType("offline")
                        .build();

        LocalServerReceiver receiver =
                new LocalServerReceiver.Builder()
                        .setPort(9999)
                        .build();

        var credential = new AuthorizationCodeInstalledApp(
                flow,
                receiver
        ).authorize("user");

        return new Gmail.Builder(
                httpTransport,
                GsonFactory.getDefaultInstance(),
                credential
        )
                .setApplicationName(APPLICATION_NAME)
                .build();
    }
}