package uk.gov.cshr.report.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.RequestEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import uk.gov.cshr.report.service.auth.IBearerTokenService;
import uk.gov.cshr.report.service.auth.RestTemplateOAuthInterceptor;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class OAuthClientConfigurationTest {
    @Test
    void tokenClientSendsBasicAuthentication() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        OAuthClientConfig config = new OAuthClientConfig();
        ReflectionTestUtils.setField(config, "oAuthServiceUrl", "https://oauth.test");
        ReflectionTestUtils.setField(config, "identityClientId", "client");
        ReflectionTestUtils.setField(config, "identityClientSecret", "secret");
        server.expect(requestTo("https://oauth.test/token"))
                .andExpect(header("Authorization", "Basic Y2xpZW50OnNlY3JldA=="))
                .andRespond(withSuccess());

        config.oAuthClient(builder).executeRequest(RequestEntity.post("/token").build(), String.class);
        server.verify();
    }

    @Test
    void serviceClientsUseInterceptorAndIndependentBaseUrls() throws Exception {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        IBearerTokenService tokens = mock(IBearerTokenService.class);
        when(tokens.getBearerToken()).thenReturn("test-token");
        RestTemplateOAuthInterceptor interceptor = new RestTemplateOAuthInterceptor(tokens);
        OAuthClientFactory factory = new OAuthClientFactory(interceptor, builder);
        var first = factory.build("https://first.test");
        var second = factory.build("https://second.test");
        server.expect(requestTo("https://first.test/path"))
                .andExpect(header("Authorization", "Bearer test-token")).andRespond(withSuccess());
        server.expect(requestTo("https://second.test/path"))
                .andExpect(header("Authorization", "Bearer test-token")).andRespond(withSuccess());

        first.executeRequest(RequestEntity.get("/path").build(), String.class);
        second.executeRequest(RequestEntity.get("/path").build(), String.class);
        verify(tokens, times(2)).getBearerToken();
        server.verify();
    }
}