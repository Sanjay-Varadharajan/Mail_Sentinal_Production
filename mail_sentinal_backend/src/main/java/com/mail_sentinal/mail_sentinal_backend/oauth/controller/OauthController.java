package com.mail_sentinal.mail_sentinal_backend.oauth.controller;

import com.mail_sentinal.mail_sentinal_backend.appuser.model.AppUser;
import com.mail_sentinal.mail_sentinal_backend.appuser.repo.AppUserRepository;
import com.mail_sentinal.mail_sentinal_backend.email.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OauthController {

    private final OAuth2AuthorizedClientService authorizedClientService;

    private final AppUserRepository appUserRepository;

    private final EmailService emailService;



    @GetMapping("/user")
    public String saveUser(OAuth2AuthenticationToken auth2AuthenticationToken){
        OAuth2AuthorizedClient client=authorizedClientService.loadAuthorizedClient(
                auth2AuthenticationToken.getAuthorizedClientRegistrationId(),
                auth2AuthenticationToken.getName()
        );

        String accessToken = client.getAccessToken().getTokenValue();
        String refreshToken = client.getRefreshToken() != null
                ? client.getRefreshToken().getTokenValue()
                : null;

        String email = auth2AuthenticationToken.getPrincipal().getAttribute("email");

        AppUser user = appUserRepository.findByEmail(email)
                .orElse(new AppUser());

        user.setEmail(email);
        user.setAccessToken(accessToken);
        user.setRefreshToken(refreshToken);

        appUserRepository.save(user);
        emailService.fetchUnreadEmails(user);

        return "User Saved Sucessfully";

    }
}
