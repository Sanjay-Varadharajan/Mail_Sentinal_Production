package com.mail_sentinal.mail_sentinal_backend.email.service;

import com.mail_sentinal.mail_sentinal_backend.appuser.model.AppUser;
import com.mail_sentinal.mail_sentinal_backend.appuser.repo.AppUserRepository;
import com.mail_sentinal.mail_sentinal_backend.email.repo.EmailRepository;
import com.mail_sentinal.mail_sentinal_backend.email.model.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final RestTemplate restTemplate;
    private final EmailRepository emailRepository;
    private final AppUserRepository appUserRepository;

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String clientId;

    @Value("${spring.security.oauth2.client.registration.google.client-secret}")
    private String clientSecret;

    /* ================= READ ONLY UNREAD MAILS ================= */

    public List<Email> fetchUnreadEmails(AppUser user) {
        List<Email> newEmails = new ArrayList<>();

        try {
            String url = "https://gmail.googleapis.com/gmail/v1/users/me/messages?q=is:unread";

            ResponseEntity<Map> response = callGmailApi(url, HttpMethod.GET, user);
            Map<String, Object> body = response.getBody();

            if (body == null || body.get("messages") == null) {
                return newEmails;
            }

            List<Map<String, String>> messages =
                    (List<Map<String, String>>) body.get("messages");

            for (Map<String, String> msg : messages) {
                String messageId = msg.get("id");

                // ✅ skip if already saved
                if (emailRepository.existsByMessageId(messageId)) {
                    continue;
                }

                Email email = fetchFullMessage(messageId, user);
                email.setMessageId(messageId); // 🔥 CRITICAL FIX

                emailRepository.save(email);
                newEmails.add(email);

                processEmail(email);
                markAsRead(messageId, user);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return newEmails;
    }

    /* ================= FETCH FULL MESSAGE ================= */

    public Email fetchFullMessage(String messageId, AppUser user) {

        String url = "https://gmail.googleapis.com/gmail/v1/users/me/messages/" + messageId;
        ResponseEntity<Map> response = callGmailApi(url, HttpMethod.GET, user);

        Map<String, Object> responseBody = response.getBody();
        if (responseBody == null || responseBody.get("payload") == null) {
            return new Email();
        }

        Map payload = (Map) responseBody.get("payload");

        Email email = new Email();

        List<Map<String, String>> headersList =
                (List<Map<String, String>>) payload.get("headers");

        if (headersList != null) {
            for (Map<String, String> header : headersList) {
                if ("Subject".equalsIgnoreCase(header.get("name"))) {
                    email.setMailSubject(header.get("value"));
                }
                if ("From".equalsIgnoreCase(header.get("name"))) {
                    email.setSenderMail(header.get("value"));
                }
            }
        }

        String body = extractBody(payload);
        email.setMailBody(body);
        email.setMailReceivedAt(LocalDateTime.now());
        email.setAppUser(user);

        return email;
    }

    /* ================= BODY EXTRACT ================= */

    private String extractBody(Map payload) {
        try {
            if (payload.get("parts") != null) {
                List<Map> parts = (List<Map>) payload.get("parts");
                for (Map part : parts) {
                    if ("text/plain".equals(part.get("mimeType"))) {
                        Map bodyMap = (Map) part.get("body");
                        String data = (String) bodyMap.get("data");
                        if (data != null) {
                            return new String(Base64.getUrlDecoder().decode(data),
                                    StandardCharsets.UTF_8);
                        }
                    }
                }
            } else {
                Map bodyMap = (Map) payload.get("body");
                String data = (String) bodyMap.get("data");
                if (data != null) {
                    return new String(Base64.getUrlDecoder().decode(data),
                            StandardCharsets.UTF_8);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    /* ================= MARK AS READ ================= */

    public void markAsRead(String messageId, AppUser user) {
        String url = "https://gmail.googleapis.com/gmail/v1/users/me/messages/"
                + messageId + "/modify";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(user.getAccessToken());
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("removeLabelIds", List.of("UNREAD"));

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(requestBody, headers);

        try {
            restTemplate.exchange(url, HttpMethod.POST, request, Void.class);
        } catch (HttpClientErrorException.Unauthorized ex) {
            String newAccessToken = refreshAccessToken(user.getRefreshToken());
            user.setAccessToken(newAccessToken);
            appUserRepository.save(user);

            headers.setBearerAuth(newAccessToken);
            request = new HttpEntity<>(requestBody, headers);

            restTemplate.exchange(url, HttpMethod.POST, request, Void.class);
        }
    }

    /* ================= TOKEN REFRESH ================= */

    public String refreshAccessToken(String refreshToken) {
        String tokenUrl = "https://oauth2.googleapis.com/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        params.add("refresh_token", refreshToken);
        params.add("grant_type", "refresh_token");

        HttpEntity<MultiValueMap<String, String>> entity =
                new HttpEntity<>(params, headers);

        Map<String, Object> response =
                restTemplate.postForObject(tokenUrl, entity, Map.class);

        return response.get("access_token").toString();
    }

    /* ================= COMMON API CALL ================= */

    private ResponseEntity<Map> callGmailApi(String url, HttpMethod method, AppUser user) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(user.getAccessToken());
        HttpEntity<?> entity = new HttpEntity<>(headers);

        try {
            return restTemplate.exchange(url, method, entity, Map.class);
        } catch (HttpClientErrorException.Unauthorized ex) {

            String newAccessToken = refreshAccessToken(user.getRefreshToken());
            user.setAccessToken(newAccessToken);
            appUserRepository.save(user);

            headers.setBearerAuth(newAccessToken);
            entity = new HttpEntity<>(headers);

            return restTemplate.exchange(url, method, entity, Map.class);
        }
    }

    /* ================= PROCESS ================= */

    public void processEmail(Email email) {
        System.out.println("Processing email: " + email.getMailSubject());
    }
}