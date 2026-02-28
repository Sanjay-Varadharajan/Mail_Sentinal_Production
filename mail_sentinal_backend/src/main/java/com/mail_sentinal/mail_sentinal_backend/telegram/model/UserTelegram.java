package com.mail_sentinal.mail_sentinal_backend.telegram.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class UserTelegram {
    @Id
    private String userId; // your internal user ID

    private String chatId;
}
