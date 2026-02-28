package com.mail_sentinal.mail_sentinal_backend.appuser.model;


import com.mail_sentinal.mail_sentinal_backend.email.model.Email;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long appUserId;

    @Column(unique = true)
    private String email;

    @Column(length = 2000)
    private String accessToken;

    @Column(length = 2000)
    private String refreshToken;

    @Column(name = "last_mail_fetch_time")
    private LocalDateTime lastMailFetchTime;

    @OneToMany(mappedBy = "appUser", cascade = CascadeType.ALL)
    private List<Email> emails;
}