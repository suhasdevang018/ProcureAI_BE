package com.example.ProcureAI.services;

import jakarta.mail.*;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.search.SubjectTerm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Properties;

@Service
public class EmailReaderService {
    @Autowired
    private EmailConfigurationService emailConfigurationService;
    public HashMap<String, String> emailReader(Long rpfId){
        Properties properties = emailConfigurationService.getImapProperties();
        String username       = emailConfigurationService.getUsername();
        String password       = emailConfigurationService.getPassword();
        String host           = emailConfigurationService.getHost();

        HashMap<String,String> vendorRepliesMap = new HashMap<>();

        try {
            Session emailSession = Session.getInstance(properties);
            Store store = emailSession.getStore("imaps");
            store.connect(host, username, password);

            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_ONLY);

            String searchTerm = "RFPID - " + rpfId;
            Message[] messages = inbox.search(new SubjectTerm(searchTerm));

            for (Message message : messages) {
                Address[] fromAddresses = message.getFrom();
                if (fromAddresses != null && fromAddresses.length > 0) {
                    String rawAddress = fromAddresses[0].toString();
                    String cleanEmail = extractEmailAddress(rawAddress);

                    try {
                        // Extract the body content of the email safely
                        String emailBody = getTextFromMessage(message);
                        String isolatedReply = isolateLatestReplyOnly(emailBody);

                        // Store it in the map. If a vendor replied multiple times,
                        // this appends new replies to the old ones, so you don't lose data.
                        vendorRepliesMap.put(cleanEmail, isolatedReply);
                    } catch (Exception e) {
                        System.err.println("Failed to read body from: " + cleanEmail);
                        e.printStackTrace();
                    }
                }
            }
            inbox.close(false);
            store.close();
        } catch (Exception e) {
            // Consider using a proper logger like SLF4J here in production
            e.printStackTrace();
        }
        return vendorRepliesMap;
    }
    private String extractEmailAddress(String rawAddress) {
        if (rawAddress.contains("<") && rawAddress.contains(">")) {
            return rawAddress.substring(rawAddress.indexOf("<") + 1, rawAddress.indexOf(">")).trim();
        }
        return rawAddress.trim();
    }
    private String getTextFromMessage(Message message) throws Exception {
        // Case 1: Simple Plain Text or HTML email
        if (message.isMimeType("text/*")) {
            return message.getContent().toString();
        }

        // Case 2: Complex Multipart Email (HTML + Plain Text + Attachments)
        if (message.isMimeType("multipart/*")) {
            MimeMultipart mimeMultipart = (MimeMultipart) message.getContent();
            return getTextFromMimeMultipart(mimeMultipart);
        }

        return "";
    }

    private String getTextFromMimeMultipart(MimeMultipart mimeMultipart) throws Exception {
        StringBuilder result = new StringBuilder();
        int count = mimeMultipart.getCount();

        for (int i = 0; i < count; i++) {
            BodyPart bodyPart = mimeMultipart.getBodyPart(i);

            if (bodyPart.isMimeType("text/plain")) {
                // Prefer plain text for LLM processing because it cuts out HTML noise
                return bodyPart.getContent().toString();
            } else if (bodyPart.isMimeType("text/html")) {
                // If only HTML is available, capture it
                String html = (String) bodyPart.getContent();
                result.append(html);
            } else if (bodyPart.getContent() instanceof MimeMultipart) {
                // Nested multipart handling
                result.append(getTextFromMimeMultipart((MimeMultipart) bodyPart.getContent()));
            }
        }
        return result.toString();
    }

    private String isolateLatestReplyOnly(String rawBody) {
        if (rawBody == null || rawBody.trim().isEmpty()) {
            return "";
        }

        // Common markers used by mainstream clients (Gmail, Outlook, Yahoo) to begin history chains
        String[] splitMarkers = {
                "-----Original Message-----",
                "________________________________",
                "From: ",
                "To: "
        };

        // 1. Check for standard email clients' explicit block lines safely
        for (String marker : splitMarkers) {
            int markerIndex = rawBody.indexOf(marker);

            // Using > 0 ensures the marker exists AND isn't at the absolute top of the email
            if (markerIndex > 0) {
                rawBody = rawBody.substring(0, markerIndex);
            }
        }

        // 2. Check for dynamic text matching standard "On [Date], [User] wrote:" line markers (Like your Gmail sample)
        // This splits right at the start of "On Sat, 23 May 2026..." text patterns using case-insensitive matches
        if (rawBody.toLowerCase().contains("\non ") && rawBody.toLowerCase().contains(" wrote:")) {
            int indexOfOn = rawBody.toLowerCase().lastIndexOf("\non ");
            int indexOfWrote = rawBody.toLowerCase().indexOf("wrote:", indexOfOn);

            if (indexOfWrote > indexOfOn) {
                rawBody = rawBody.substring(0, indexOfOn);
            }
        }

        return rawBody.trim();
    }
}
