package com.mail_sentinal.mail_sentinal_backend.email.model;

import com.mail_sentinal.mail_sentinal_backend.appuser.model.AppUser;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@EntityListeners(AuditingEntityListener.class)
public class Email {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long mailId;

    private String senderMail;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private AppUser appUser;

    @Column(unique = true)
    private String messageId;

    private String mailSubject;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String mailBody;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime mailReceivedAt;

    private boolean processed = false;



}
