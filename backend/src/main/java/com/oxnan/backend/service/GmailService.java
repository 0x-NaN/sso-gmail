package com.oxnan.backend.service;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.Message;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.UserCredentials;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class GmailService
{
    private static final Logger log = LoggerFactory.getLogger(GmailService.class);

    private final String clientId;
    private final String clientSecret;
    private final String refreshToken;
    private final String senderEmail;

    public GmailService(
            @Value("${GMAIL_CLIENT_ID:${GOOGLE_CLIENT_ID:}}") String clientId,
            @Value("${GMAIL_CLIENT_SECRET:${GOOGLE_CLIENT_SECRET:}}") String clientSecret,
            @Value("${GMAIL_REFRESH_TOKEN:}") String refreshToken,
            @Value("${GMAIL_SENDER_EMAIL:}") String senderEmail)
    {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.refreshToken = refreshToken;
        this.senderEmail = senderEmail;

        if (!isConfigured())
        {
            log.warn("Gmail API credentials are missing; reminder emails are disabled.");
        }
    }

    public boolean sendPlainTextEmail(String toEmail, String subject, String body)
    {
        if (!isConfigured())
        {
            log.warn("Skipping reminder email to {} because Gmail credentials are not configured.", toEmail);
            return false;
        }

        try
        {
            UserCredentials credentials = UserCredentials.newBuilder()
                    .setClientId(clientId)
                    .setClientSecret(clientSecret)
                    .setRefreshToken(refreshToken)
                    .build();

            Gmail gmail = new Gmail.Builder(
                    GoogleNetHttpTransport.newTrustedTransport(),
                    GsonFactory.getDefaultInstance(),
                    new HttpCredentialsAdapter(credentials))
                    .setApplicationName("sso-gmail")
                    .build();

            // RFC 2822 raw message encoded as base64url for Gmail API
            String rawMessage = "To: " + toEmail + "\r\n"
                    + "From: " + senderEmail + "\r\n"
                    + "Subject: " + subject + "\r\n"
                    + "Content-Type: text/plain; charset=UTF-8\r\n"
                    + "\r\n"
                    + body;

            String encoded = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(rawMessage.getBytes(StandardCharsets.UTF_8));

            Message message = new Message();
            message.setRaw(encoded);
            gmail.users().messages().send("me", message).execute();
            return true;
        }
        catch (Exception ex)
        {
            log.error("Failed to send reminder email to {}: {}", toEmail, ex.getMessage());
            return false;
        }
    }

    private boolean isConfigured()
    {
        return !isBlank(clientId)
                && !isBlank(clientSecret)
                && !isBlank(refreshToken)
                && !isBlank(senderEmail);
    }

    private boolean isBlank(String value)
    {
        return value == null || value.trim().isEmpty();
    }
}
