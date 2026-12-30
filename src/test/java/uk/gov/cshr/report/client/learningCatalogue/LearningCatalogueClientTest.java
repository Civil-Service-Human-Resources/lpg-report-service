package uk.gov.cshr.report.client.learningCatalogue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.RequestEntity;
import org.springframework.test.util.ReflectionTestUtils;
import uk.gov.cshr.report.client.IHttpClient;
import uk.gov.cshr.report.domain.catalogue.Event;
import uk.gov.cshr.report.domain.catalogue.Module;
import uk.gov.cshr.report.service.ParameterizedTypeReferenceFactory;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class LearningCatalogueClientTest {
    private final IHttpClient httpClient = mock(IHttpClient.class);
    private final ParameterizedTypeReferenceFactory types = new ParameterizedTypeReferenceFactory();
    private LearningCatalogueClient client;

    @BeforeEach
    void setUp() {
        client = new LearningCatalogueClient(httpClient, types);
        ReflectionTestUtils.setField(client, "learningCatalogueEventsUrl", "/events");
        ReflectionTestUtils.setField(client, "learningCatalogueReportingModulesUrl", "/reporting-modules");
        ReflectionTestUtils.setField(client, "modulesForCourseIdsUrl", "/modules");
        ReflectionTestUtils.setField(client, "modulesForCourseIdsBatchSize", 2);
    }

    @Test
    void getsEventsAndReportingModulesWithTheirResponseTypes() {
        Map<String, Event> events = Map.of("event", new Event());
        Map<String, Module> modules = Map.of("module", new Module());
        when(httpClient.executeMapRequest(any(), eq(types.createMapReference(Event.class)))).thenReturn(events);
        when(httpClient.executeMapRequest(any(), eq(types.createMapReference(Module.class)))).thenReturn(modules);

        assertSame(events, client.getEvents());
        assertSame(modules, client.getReportingModules());
        verify(httpClient).executeMapRequest(argThat(request -> matches(request, "/events")), eq(types.createMapReference(Event.class)));
        verify(httpClient).executeMapRequest(argThat(request -> matches(request, "/reporting-modules")), eq(types.createMapReference(Module.class)));
    }

    @Test
    void batchesCourseIdsMergesResultsAndIgnoresNullResponses() {
        Module first = new Module();
        Module last = new Module();
        when(httpClient.executeMapRequest(any(), eq(types.createMapReference(Module.class))))
                .thenReturn(Map.of("first", first), null, Map.of("last", last));

        assertEquals(Map.of("first", first, "last", last), client.getModulesForCourseIds(List.of("1", "2", "3", "4", "5")));
        var order = inOrder(httpClient);
        order.verify(httpClient).executeMapRequest(argThat(request -> matches(request, "/modules?courseIds=1,2")), eq(types.createMapReference(Module.class)));
        order.verify(httpClient).executeMapRequest(argThat(request -> matches(request, "/modules?courseIds=3,4")), eq(types.createMapReference(Module.class)));
        order.verify(httpClient).executeMapRequest(argThat(request -> matches(request, "/modules?courseIds=5")), eq(types.createMapReference(Module.class)));
        order.verifyNoMoreInteractions();
    }

    @Test
    void emptyCourseIdsDoNotMakeRequests() {
        assertTrue(client.getModulesForCourseIds(List.of()).isEmpty());
        verifyNoInteractions(httpClient);
    }

    @Test
    void propagatesHttpErrorsAndStopsBatching() {
        RuntimeException failure = new RuntimeException("catalogue unavailable");
        when(httpClient.executeMapRequest(any(), eq(types.createMapReference(Module.class)))).thenThrow(failure);
        assertSame(failure, assertThrows(RuntimeException.class, () -> client.getModulesForCourseIds(List.of("1", "2", "3"))));
        verify(httpClient, times(1)).executeMapRequest(any(), eq(types.createMapReference(Module.class)));
    }

    private boolean matches(RequestEntity<?> request, String url) {
        return request.getMethod() == HttpMethod.GET && request.getBody() == null
                && request instanceof RequestEntity.UriTemplateRequestEntity<?> template
                && url.equals(template.getUriTemplate());
    }
}
