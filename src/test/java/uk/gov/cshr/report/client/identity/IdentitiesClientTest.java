package uk.gov.cshr.report.client.identity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpMethod;
import org.springframework.http.RequestEntity;
import org.springframework.test.util.ReflectionTestUtils;
import uk.gov.cshr.report.client.IHttpClient;
import uk.gov.cshr.report.domain.identity.Identity;
import uk.gov.cshr.report.service.ParameterizedTypeReferenceFactory;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class IdentitiesClientTest {
    private final IHttpClient httpClient = mock(IHttpClient.class);
    private final ParameterizedTypeReferenceFactory factory = new ParameterizedTypeReferenceFactory();
    private final IdentitiesClient client = new IdentitiesClient(httpClient, factory);

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(client, "identityMapMaxBatchSize", 2);
        ReflectionTestUtils.setField(client, "identitiesMapForLearnerUidsUrl", "https://identity.test/identities");
    }

    @Test
    void batchesRequestsAndMergesResponsesIncludingNull() {
        Identity first = new Identity();
        Identity last = new Identity();
        when(httpClient.executeMapRequest(any(), eq(factory.createMapReference(Identity.class))))
                .thenReturn(Map.of("a", first), null, Map.of("e", last));

        assertEquals(Map.of("a", first, "e", last), client.getIdentitiesFromUids(List.of("a", "b", "c", "d", "e")));

        ArgumentCaptor<RequestEntity> requests = ArgumentCaptor.forClass(RequestEntity.class);
        verify(httpClient, times(3)).executeMapRequest(requests.capture(), eq(factory.createMapReference(Identity.class)));
        assertEquals(List.of("https://identity.test/identities?uids=a,b", "https://identity.test/identities?uids=c,d",
                "https://identity.test/identities?uids=e"), requests.getAllValues().stream()
                .map(request -> ((RequestEntity.UriTemplateRequestEntity<?>) request).getUriTemplate()).toList());
        requests.getAllValues().forEach(request -> {
            assertEquals(HttpMethod.GET, request.getMethod());
            assertNull(request.getBody());
        });
    }

    @Test
    void emptyInputDoesNotCallHttpClient() {
        assertTrue(client.getIdentitiesFromUids(List.of()).isEmpty());
        verifyNoInteractions(httpClient);
    }

    @Test
    void propagatesHttpErrors() {
        RuntimeException failure = new RuntimeException("request failed");
        when(httpClient.executeMapRequest(any(), eq(factory.createMapReference(Identity.class)))).thenThrow(failure);
        assertSame(failure, assertThrows(RuntimeException.class, () -> client.getIdentitiesFromUids(List.of("a"))));
    }
}
