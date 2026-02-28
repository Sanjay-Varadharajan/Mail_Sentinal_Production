package com.mail_sentinal.mail_sentinal_backend.email.service;

import com.mail_sentinal.mail_sentinal_backend.email.repo.EmailRepository;
import com.mail_sentinal.mail_sentinal_backend.email.model.Email;
import com.mail_sentinal.mail_sentinal_backend.ml.service.MLServiceClient;
import com.mail_sentinal.mail_sentinal_backend.fraudresult.model.FraudResult;
import com.mail_sentinal.mail_sentinal_backend.fraudresult.repo.FraudResultRepository;
import com.mail_sentinal.mail_sentinal_backend.telegram.alert.FraudAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@RequiredArgsConstructor
@Service
public class EmailProcessingService {

    private final EmailRepository emailRepository;
    private final MLServiceClient mlServiceClient;
    private final FraudResultRepository fraudResultRepository;
    private final FraudAlertService fraudAlertService;



    public void processLatestEmails() {

        List<Email> emails = emailRepository.findByProcessedFalse();

        for (Email email : emails) {

            if (fraudResultRepository.existsByEmail(email)) {
                email.setProcessed(true);
                emailRepository.save(email);
                continue;
            }

            FraudResult result = mlServiceClient.analyzeEmail(email);
            System.out.println("Prediction from ML: " + result.getPrediction());
            String prediction = result.getPrediction();
            boolean isFraud = prediction != null &&
                    (prediction.equalsIgnoreCase("fraud")
                            || prediction.equalsIgnoreCase("phishing")
                            || prediction.equalsIgnoreCase("scam"));

            result.setFraud(isFraud);
            System.out.println("Is Fraud? " + result.isFraud());
            result.setAnalyzedAt(LocalDateTime.now());
            result.setEmail(email);
            fraudResultRepository.save(result);

            if (result.isFraud()) {
                System.out.println("Fraud detected. Sending Telegram alert...");
                long userId = email.getAppUser().getAppUserId();// you must have a way to know which user owns this mailbox
                System.out.println("UserId: " + userId);
                String message = "🚨 Fraud Detected!\nFrom: " + email.getSenderMail() + "\nSubject: " + email.getMailSubject() + "\nBody: "+email.getMailBody() + "\nFraud: "+"Fraud Confirmed";
                fraudAlertService.notifyFraud(userId, message);
            }


            email.setProcessed(true);
             // ← also missing!
            emailRepository.save(email);
        }
    }

}
