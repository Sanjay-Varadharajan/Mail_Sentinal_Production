package com.mail_sentinal.mail_sentinal_backend.oauth.handler;

import com.mail_sentinal.mail_sentinal_backend.appuser.model.AppUser;
import com.mail_sentinal.mail_sentinal_backend.appuser.repo.AppUserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuthSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Autowired
    private AppUserRepository userRepository;
    @Autowired
    private OAuth2AuthorizedClientService authorizedClientService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        OAuth2AuthenticationToken authToken = (OAuth2AuthenticationToken) authentication;

        OAuth2AuthorizedClient client =
                authorizedClientService.loadAuthorizedClient(
                        authToken.getAuthorizedClientRegistrationId(),
                        authToken.getName()
                );

        String accessToken = client.getAccessToken().getTokenValue();
        String refreshToken = client.getRefreshToken() != null
                ? client.getRefreshToken().getTokenValue()
                : null;

        String email = authToken.getPrincipal().getAttribute("email");

        // Fetch existing user or create new
        AppUser user = userRepository.findByEmail(email).orElse(new AppUser());
        user.setEmail(email);
        user.setAccessToken(accessToken);
        user.setRefreshToken(refreshToken);

        // Save user to DB and get ID (for new users)
        user = userRepository.save(user);

        // Redirect to success page with userId for Telegram deep link
        response.sendRedirect("/success?userId=" + user.getAppUserId());
    }
}