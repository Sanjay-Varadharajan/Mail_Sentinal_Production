package com.mail_sentinal.mail_sentinal_backend.useranalytics.service;

import com.mail_sentinal.mail_sentinal_backend.fraudresult.model.FraudResult;
import com.mail_sentinal.mail_sentinal_backend.fraudresult.repo.FraudResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final FraudResultRepository fraudResultRepository;

    public List<FraudResult> viewAllAnalytics() {
        return fraudResultRepository.findAll();
    }
}
