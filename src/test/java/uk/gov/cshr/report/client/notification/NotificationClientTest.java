package uk.gov.cshr.report.client.notification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.RequestEntity;
import org.springframework.test.util.ReflectionTestUtils;
import uk.gov.cshr.report.client.IHttpClient;
import uk.gov.cshr.report.dto.MessageDto;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NotificationClientTest {
    private final IHttpClient httpClient = mock(IHttpClient.class);
    private final MessageDto message = new MessageDto("person@example.com", "report-ready", Map.of("name", "Sam"), "ref");
    private NotificationClient client;

    @BeforeEach
    void setUp() {
        client = new NotificationClient(httpClient);
        ReflectionTestUtils.setField(client, "sendEmailEndpointTemplate", "/emails/{{TEMPLATE_NAME}}");
    }

    @Test
    void postsMessageToTemplateEndpoint() {
        client.sendEmail(message);

        verify(httpClient).executeRequest(argThat(request -> request.getMethod() == HttpMethod.POST
                && request.getBody() == message
                && request instanceof RequestEntity.UriTemplateRequestEntity<?> template
                && "/emails/report-ready".equals(template.getUriTemplate())), eq(Void.class));
        verifyNoMoreInteractions(httpClient);
    }

    @Test
    void propagatesHttpErrors() {
        RuntimeException failure = new RuntimeException("notification unavailable");
        when(httpClient.executeRequest(any(), eq(Void.class))).thenThrow(failure);

        assertSame(failure, assertThrows(RuntimeException.class, () -> client.sendEmail(message)));
    }
}
