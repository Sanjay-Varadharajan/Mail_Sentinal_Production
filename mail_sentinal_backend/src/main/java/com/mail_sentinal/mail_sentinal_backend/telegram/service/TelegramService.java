package com.mail_sentinal.mail_sentinal_backend.telegram.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class TelegramService {

    @Value("${telegram.bot.token}")
    private String botToken;

    private String getBaseUrl() {
        return "https://api.telegram.org/bot" + botToken + "/sendMessage";
    }


    private final RestTemplate restTemplate=new RestTemplate();

        public void sendMessage (String chatId, String message){
            try {
                String BASE_URL = "https://api.telegram.org/bot" + botToken + "/sendMessage";

                String Message = message, StandardCharsets;
                String url = BASE_URL + "?chat_id=" + chatId + "&text=" + message;

                RestTemplate restTemplate = new RestTemplate();
                restTemplate.getForObject(url, String.class); // call Telegram API
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
