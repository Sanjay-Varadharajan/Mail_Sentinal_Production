package com.mail_sentinal.mail_sentinal_backend.telegram.alert;

import com.mail_sentinal.mail_sentinal_backend.telegram.service.TelegramService;
import com.mail_sentinal.mail_sentinal_backend.telegram.model.UserTelegram;
import com.mail_sentinal.mail_sentinal_backend.telegram.repo.UserTelegramRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FraudAlertService {

    @Autowired
    private TelegramService telegramService;

    @Autowired
    private UserTelegramRepository chatIdRepository;

    public void notifyFraud(long userId, String message) {
        String userIdStr = String.valueOf(userId);
        UserTelegram ut = chatIdRepository.findByUserId(userIdStr);
        String chatId = chatIdRepository.getChatIdByUserId(String.valueOf(userId));
        System.out.println("Chat ID: " + chatId);

        if (chatId != null) {
            telegramService.sendMessage(chatId, message);
        } else {
            System.out.println("Chat ID not found for user " + userId);
        }

        System.out.println("notifyFraud() called");
        System.out.println("Looking for userId: " + userId);
    }
}