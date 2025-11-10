package com.kbalazsworks.wso2_ids_poc_backend;

import com.kbalazsworks.simple_oidc.entities.grant_type.ClientCredentials;
import com.kbalazsworks.simple_oidc.enums.GrantTypeEnum;
import com.kbalazsworks.simple_oidc.services.CommunicationService;
import com.kbalazsworks.simple_oidc.services.GrantStoreService;
import com.kbalazsworks.simple_oidc.services.OidcCommunicationService;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
@Slf4j
public class Call
{
    private final OidcCommunicationService oidcCommunicationService;
    private final CommunicationService communicationService;
    private final GrantStoreService grantStoreService;
    private final OkHttpService okHttpService;

    @SneakyThrows
    @PostConstruct
    public void call()
    {
        grantStoreService.addGrant(
            "wso2_client_credentials", new ClientCredentials(
                "JbtdMd6qUw4DtrW3fbsbg9POgAAa",
                "5iu7NHOtsBWPkoMkErdzGcBvcP017UhKLcL6QRQVzLoa",
                List.of(
                    "internal_oauth2_introspect",
                    "internal_oidc_scope_mgt_view",
                    "internal_org_oidc_scope_mgt_view",
                    "read",
                    "write",
                    "magic"
                ),
                GrantTypeEnum.CLIENT_CREDENTIALS.getValue(),
                Map.of()
            )
        );
        grantStoreService.protectStore();

        log.info("Calling token endpoint");
        log.info("loadOidcConfig {}", oidcCommunicationService.loadOidcConfig());
        var token = communicationService.callTokenEndpoint("wso2_client_credentials");
        log.info("token response: {}", token);
        log.info("access token: {}", token.getAccessToken());

        log.info(
            okHttpService.get(
                "http://localhost.balazskrizsan.com:8020/client-credentials",
                Map.of(),
                Map.of("Authorization", "Bearer " + token.getAccessToken()),
                String.class
            )
        );

        log.info(
            okHttpService.get(
                "http://localhost.balazskrizsan.com:8020/client-credentials",
                Map.of(),
                Map.of(),
                String.class
            )
        );

        log.info(
            okHttpService.get(
                "https://localhost.balazskrizsan.com:8443/client-credentials",
                Map.of(),
                Map.of("Authorization", "Bearer " + token.getAccessToken()),
                String.class
            )
        );

        log.info(
            okHttpService.get(
                "https://localhost.balazskrizsan.com:8443/client-credentials",
                Map.of(),
                Map.of(),
                String.class
            )
        );
    }
}
