package com.mail_sentinal.mail_sentinal_backend.telegram.repo;

import com.mail_sentinal.mail_sentinal_backend.telegram.model.UserTelegram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserTelegramRepository extends JpaRepository<UserTelegram,String> {
    @Query("SELECT u.chatId FROM UserTelegram u WHERE u.userId = :userId")
    String getChatIdByUserId(@Param("userId") String userId);

    UserTelegram findByUserId(String userIdStr);
}

