package com.mail_sentinal.mail_sentinal_backend.fraudresult.repo;

import com.mail_sentinal.mail_sentinal_backend.email.model.Email;
import com.mail_sentinal.mail_sentinal_backend.fraudresult.model.FraudResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FraudResultRepository extends JpaRepository<FraudResult,Long> {
    boolean existsByEmail(Email email);
}
