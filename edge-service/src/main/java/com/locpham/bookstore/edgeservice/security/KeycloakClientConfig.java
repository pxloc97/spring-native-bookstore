package com.locpham.bookstore.edgeservice.security;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.InMemoryReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.IdTokenClaimNames;

@Configuration
@ConditionalOnProperty("polar.keycloak.browser-url")
class KeycloakClientConfig {

    @Bean
    ReactiveClientRegistrationRepository keycloakClientRegistration(
            @Value("${polar.keycloak.browser-url}") String browserUrl,
            @Value("${KEYCLOAK_URL}") String internalUrl,
            @Value("${spring.security.oauth2.client.registration.keycloak.client-id}")
                    String clientId) {
        String realm = "/realms/PolarBookshop";
        String protocol = "/protocol/openid-connect";
        String issuer = browserUrl + realm;
        String browser = issuer + protocol;
        String internal = internalUrl + realm + protocol;

        // Keep the public issuer while sending server-to-server requests over the Docker network.
        var registration =
                ClientRegistration.withRegistrationId("keycloak")
                        .clientId(clientId)
                        .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                        .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                        .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                        .scope("openid", "roles")
                        .issuerUri(issuer)
                        .authorizationUri(browser + "/auth")
                        .tokenUri(internal + "/token")
                        .jwkSetUri(internal + "/certs")
                        .userInfoUri(internal + "/userinfo")
                        .userNameAttributeName(IdTokenClaimNames.SUB)
                        .providerConfigurationMetadata(
                                Map.of("end_session_endpoint", browser + "/logout"))
                        .build();
        return new InMemoryReactiveClientRegistrationRepository(registration);
    }
}
