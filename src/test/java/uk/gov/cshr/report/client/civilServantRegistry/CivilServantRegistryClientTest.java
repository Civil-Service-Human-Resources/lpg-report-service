package uk.gov.cshr.report.client.civilServantRegistry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpMethod;
import org.springframework.http.RequestEntity;
import org.springframework.test.util.ReflectionTestUtils;
import uk.gov.cshr.report.client.IHttpClient;
import uk.gov.cshr.report.domain.registry.CivilServant;
import uk.gov.cshr.report.domain.registry.GetCivilServantsForUidsParams;
import uk.gov.cshr.report.service.ParameterizedTypeReferenceFactory;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CivilServantRegistryClientTest {
    private final IHttpClient http = mock(IHttpClient.class);
    private final ParameterizedTypeReferenceFactory references = new ParameterizedTypeReferenceFactory();
    private final CivilServantRegistryClient client = new CivilServantRegistryClient(http, references);

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(client, "civilServantsUrl", "/servants");
        ReflectionTestUtils.setField(client, "civilServantsForUidsUrl", "/servants/uids");
        ReflectionTestUtils.setField(client, "maxUidsSize", 2);
    }

    @Test
    void getsCivilServantsUsingMapReference() {
        CivilServant servant = mock(CivilServant.class);
        Map<String, CivilServant> response = Map.of("a", servant);
        when(http.executeMapRequest(any(), eq(references.createMapReference(CivilServant.class)))).thenReturn(response);

        assertSame(response, client.getCivilServants());
        ArgumentCaptor<RequestEntity> request = ArgumentCaptor.forClass(RequestEntity.class);
        verify(http).executeMapRequest(request.capture(), eq(references.createMapReference(CivilServant.class)));
        assertEquals(HttpMethod.GET, request.getValue().getMethod());
        assertEquals("/servants", ((RequestEntity.UriTemplateRequestEntity<?>) request.getValue()).getUriTemplate());
    }

    @Test
    void mergesBatchedResponsesAndIgnoresNullResponses() {
        CivilServant first = mock(CivilServant.class);
        CivilServant last = mock(CivilServant.class);
        when(http.executeMapRequest(any(), eq(references.createMapReference(CivilServant.class))))
                .thenReturn(Map.of("a", first), null, Map.of("b", last));
        List<String> ids = List.of("a", "b", "c", "d", "e");

        assertEquals(Map.of("a", first, "b", last), client.getCivilServantMapForLearnerIds(ids, 42));
        ArgumentCaptor<RequestEntity> requests = ArgumentCaptor.forClass(RequestEntity.class);
        verify(http, times(3)).executeMapRequest(requests.capture(), eq(references.createMapReference(CivilServant.class)));
        for (RequestEntity request : requests.getAllValues()) {
            assertEquals(HttpMethod.POST, request.getMethod());
            assertEquals("/servants/uids", ((RequestEntity.UriTemplateRequestEntity<?>) request).getUriTemplate());
            GetCivilServantsForUidsParams body = (GetCivilServantsForUidsParams) request.getBody();
            // Currently each request contains all IDs, rather than its batch.
            assertEquals(ids, body.getUids());
            assertEquals(42, body.getOrganisationId());
        }
    }

    @Test
    void emptyIdsAvoidRequestsAndHttpErrorsPropagate() {
        assertEquals(Map.of(), client.getCivilServantMapForLearnerIds(List.of(), null));
        verifyNoInteractions(http);
        RuntimeException failure = new RuntimeException("registry unavailable");
        when(http.executeMapRequest(any(), any())).thenThrow(failure);
        assertSame(failure, assertThrows(RuntimeException.class, client::getCivilServants));
        assertSame(failure, assertThrows(RuntimeException.class,
                () -> client.getCivilServantMapForLearnerIds(List.of("a"), null)));
    }
}
