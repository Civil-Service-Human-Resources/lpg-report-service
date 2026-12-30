package uk.gov.cshr.report.client.identity.oauth;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpMethod;
import org.springframework.http.RequestEntity;
import org.springframework.test.util.ReflectionTestUtils;
import uk.gov.cshr.report.client.IHttpClient;
import uk.gov.cshr.report.domain.identity.OAuthToken;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OAuthClientTest {
    private final IHttpClient httpClient = mock(IHttpClient.class);
    private final OAuthClient client = new OAuthClient(httpClient);

    @Test
    void postsClientCredentialsGrantAndReturnsToken() {
        ReflectionTestUtils.setField(client, "oauthTokenUrl", "https://identity.test/token");
        OAuthToken token = new OAuthToken();
        when(httpClient.executeRequest(any(), eq(OAuthToken.class))).thenReturn(token);

        assertSame(token, client.getAccessToken());
        ArgumentCaptor<RequestEntity> request = ArgumentCaptor.forClass(RequestEntity.class);
        verify(httpClient).executeRequest(request.capture(), eq(OAuthToken.class));
        assertEquals(HttpMethod.POST, request.getValue().getMethod());
        assertEquals("https://identity.test/token?grant_type=client_credentials",
                ((RequestEntity.UriTemplateRequestEntity<?>) request.getValue()).getUriTemplate());
        assertNull(request.getValue().getBody());
    }

    @Test
    void propagatesHttpErrors() {
        ReflectionTestUtils.setField(client, "oauthTokenUrl", "https://identity.test/token");
        RuntimeException failure = new RuntimeException("request failed");
        when(httpClient.executeRequest(any(), eq(OAuthToken.class))).thenThrow(failure);
        assertSame(failure, assertThrows(RuntimeException.class, client::getAccessToken));
    }
}
