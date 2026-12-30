package uk.gov.cshr.report.config;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import uk.gov.cshr.report.client.HttpClient;
import uk.gov.cshr.report.client.IHttpClient;
import uk.gov.cshr.report.service.auth.RestTemplateOAuthInterceptor;

@Service
public class OAuthClientFactory {

    private final RestTemplateOAuthInterceptor restTemplateOAuthInterceptor;
    private final RestClient.Builder restClientBuilder;

    public OAuthClientFactory(RestTemplateOAuthInterceptor restTemplateOAuthInterceptor, RestClient.Builder restClientBuilder) {
        this.restTemplateOAuthInterceptor = restTemplateOAuthInterceptor;
        this.restClientBuilder = restClientBuilder;
    }

    public IHttpClient build(String baseUrl){
        RestClient restClient = restClientBuilder.clone()
                .baseUrl(baseUrl)
                .requestInterceptor(restTemplateOAuthInterceptor)
                .build();

        return new HttpClient(restClient);
    }
}
