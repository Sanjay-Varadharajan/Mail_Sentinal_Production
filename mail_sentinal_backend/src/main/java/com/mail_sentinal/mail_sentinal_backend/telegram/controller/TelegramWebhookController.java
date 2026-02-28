package com.mail_sentinal.mail_sentinal_backend.telegram.controller;


import com.mail_sentinal.mail_sentinal_backend.telegram.model.UserTelegram;
import com.mail_sentinal.mail_sentinal_backend.telegram.repo.UserTelegramRepository;
import com.mail_sentinal.mail_sentinal_backend.telegram.service.TelegramService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/telegram")
public class TelegramWebhookController {

    @Autowired
    private UserTelegramRepository userTelegramRepository;

    @Autowired
    private TelegramService telegramService;

    @PostMapping("/update")
    public void receiveUpdate(@RequestBody Map<String, Object> update) {

        Map<String, Object> message = (Map<String, Object>) update.get("message");
        if (message == null) return;

        Map<String, Object> chat = (Map<String, Object>) message.get("chat");
        String chatId = String.valueOf(chat.get("id"));
        String text = (String) message.get("text");

        if (text == null) return;

        // Case 1: Correct format
        if (text.startsWith("/start ")) {

            String userId = text.substring(7).trim();

            if (userId.isEmpty()) {
                telegramService.sendMessage(chatId,
                        "⚠ Please send command like this:\n/start "+userId);
                return;
            }

            // Save mapping
            UserTelegram ut = new UserTelegram(userId, chatId);
            userTelegramRepository.save(ut);

            telegramService.sendMessage(chatId,
                    "✅ Telegram notifications activated successfully!\n" +
                            "You will now receive phishing alerts here.");

            System.out.println("Saved mapping: userId=" + userId + ", chatId=" + chatId);
        }

        // Case 2: Just /start
        else if (text.equals("/start")) {
            telegramService.sendMessage(chatId,
                    "⚠ Please send command like this:\n/start 1");
        }
    }
}