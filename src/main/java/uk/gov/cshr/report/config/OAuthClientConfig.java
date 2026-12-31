package uk.gov.cshr.report.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import uk.gov.cshr.report.client.HttpClient;
import uk.gov.cshr.report.client.IHttpClient;

@Configuration
public class OAuthClientConfig {
    @Value("${oauth.serviceUrl}")
    private String oAuthServiceUrl;

    @Value("${oauth.clientId}")
    private String identityClientId;

    @Value("${oauth.clientSecret}")
    private String identityClientSecret;

    @Bean(name = "oAuthClient")
    IHttpClient oAuthClient(RestClient.Builder restClientBuilder){
        RestClient restClient = restClientBuilder.clone()
                .baseUrl(oAuthServiceUrl)
                .defaultHeaders(headers -> headers.setBasicAuth(identityClientId, identityClientSecret))
                .build();

        return new HttpClient(restClient);
    }


}
