package com.mail_sentinal.mail_sentinal_backend.email.scheduler;

import com.mail_sentinal.mail_sentinal_backend.appuser.model.AppUser;
import com.mail_sentinal.mail_sentinal_backend.appuser.repo.AppUserRepository;
import com.mail_sentinal.mail_sentinal_backend.email.service.EmailProcessingService;
import com.mail_sentinal.mail_sentinal_backend.email.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailFetchScheduler {

    private final EmailService emailService;
    private final AppUserRepository appUserRepository;
    private final EmailProcessingService emailProcessingService;

    @Scheduled(fixedDelay = 30000)
    public void autoScanAllUsers() {

        List<AppUser> users = appUserRepository.findAll();

        for (AppUser user : users) {
            emailService.fetchUnreadEmails(user);
        }

        emailProcessingService.processLatestEmails();

        System.out.println("Emails fetched and processed");
    }
}