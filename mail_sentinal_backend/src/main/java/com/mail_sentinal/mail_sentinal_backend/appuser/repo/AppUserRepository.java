package com.mail_sentinal.mail_sentinal_backend.appuser.repo;

import com.mail_sentinal.mail_sentinal_backend.appuser.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser,Integer> {
    Optional<AppUser> findByEmail(String email);
}
