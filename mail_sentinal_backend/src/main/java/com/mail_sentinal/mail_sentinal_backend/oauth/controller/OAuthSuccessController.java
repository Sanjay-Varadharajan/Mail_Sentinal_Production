package com.mail_sentinal.mail_sentinal_backend.oauth.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@Controller
public class OAuthSuccessController {
    @GetMapping("/success")
    public String successPage(@RequestParam(required = false) String userId,
                              Map<String, Object> model) {
        // Generate Telegram deep link dynamically
        String telegramBotUsername = "MailSentinelBot";
        String deepLink = "https://t.me/" + "mail_sentinal_bot" + "?start=" + userId ;

        model.put("telegramLink", deepLink);
        model.put("userId", userId);

        // Return a Thymeleaf (or HTML) page to show the button
        return "success"; // make success.html in src/main/resources/templates
    }
}

