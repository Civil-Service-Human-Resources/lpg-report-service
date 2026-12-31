package uk.gov.cshr.report.client.learnerRecord;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpMethod;
import org.springframework.http.RequestEntity;
import org.springframework.test.util.ReflectionTestUtils;
import uk.gov.cshr.report.client.IHttpClient;
import uk.gov.cshr.report.domain.learnerrecord.Booking;
import uk.gov.cshr.report.domain.learnerrecord.FromToParamsCourseIds;
import uk.gov.cshr.report.domain.learnerrecord.FromToParamsUserIds;
import uk.gov.cshr.report.domain.learnerrecord.ModuleRecord;
import uk.gov.cshr.report.exception.IllegalTypeException;
import uk.gov.cshr.report.service.ParameterizedTypeReferenceFactory;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class LearnerRecordClientTest {
    private final IHttpClient http = mock(IHttpClient.class);
    private final ParameterizedTypeReferenceFactory references = new ParameterizedTypeReferenceFactory();
    private final LearnerRecordClient client = new LearnerRecordClient(http, references);
    private final LocalDate from = LocalDate.of(2024, 1, 2);
    private final LocalDate to = LocalDate.of(2024, 2, 3);

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(client, "learnerRecordBookingsEndpointUrl", "/bookings");
        ReflectionTestUtils.setField(client, "learnerRecordEventsUrl", "/events");
        ReflectionTestUtils.setField(client, "moduleRecordBatchSize", 2);
        ReflectionTestUtils.setField(client, "moduleRecordsForDateRangeAndLearnersUrl", "/learners");
        ReflectionTestUtils.setField(client, "moduleRecordsForCourseIdsUrl", "/courses");
    }

    @Test
    void getsBookingsWithDateRangeAndReturnsResponse() {
        List<Booking> result = List.of(mock(Booking.class));
        when(http.executeListRequest(any(), eq(references.createListReference(Booking.class)))).thenReturn(result);
        assertSame(result, client.getBookings(from, to));
        ArgumentCaptor<RequestEntity> request = ArgumentCaptor.forClass(RequestEntity.class);
        verify(http).executeListRequest(request.capture(), eq(references.createListReference(Booking.class)));
        assertEquals(HttpMethod.GET, request.getValue().getMethod());
        assertEquals("/bookings?from=2024-01-02&to=2024-02-03", ((RequestEntity.UriTemplateRequestEntity<?>) request.getValue()).getUriTemplate());
    }

    @Test
    void batchesLearnersAndIgnoresNullResponses() {
        ModuleRecord record = mock(ModuleRecord.class);
        when(http.executeListRequest(any(), eq(references.createListReference(ModuleRecord.class))))
                .thenReturn(List.of(record), (List<ModuleRecord>) null);
        assertEquals(List.of(record), client.getModuleRecordsForDateRangeAndLearnerIds(from, to, List.of("a", "b", "c")));
        ArgumentCaptor<RequestEntity> requests = ArgumentCaptor.forClass(RequestEntity.class);
        verify(http, times(2)).executeListRequest(requests.capture(), eq(references.createListReference(ModuleRecord.class)));
        for (int i = 0; i < 2; i++) {
            RequestEntity request = requests.getAllValues().get(i);
            assertEquals(HttpMethod.POST, request.getMethod());
            assertEquals("/learners", ((RequestEntity.UriTemplateRequestEntity<?>) request).getUriTemplate());
            FromToParamsUserIds body = (FromToParamsUserIds) request.getBody();
            assertEquals(from, body.getFrom());
            assertEquals(to, body.getTo());
            assertEquals(i == 0 ? List.of("a", "b") : List.of("c"), body.getLearnerIds());
        }
    }

    @Test
    void batchesCoursesAndCombinesResponses() {
        ModuleRecord first = mock(ModuleRecord.class);
        ModuleRecord second = mock(ModuleRecord.class);
        when(http.executeListRequest(any(), eq(references.createListReference(ModuleRecord.class))))
                .thenReturn(List.of(first), List.of(second));
        assertEquals(List.of(first, second), client.getModuleRecordsForCourseIds(from, to, List.of("a", "b", "c")));
        ArgumentCaptor<RequestEntity> requests = ArgumentCaptor.forClass(RequestEntity.class);
        verify(http, times(2)).executeListRequest(requests.capture(), eq(references.createListReference(ModuleRecord.class)));
        for (int i = 0; i < 2; i++) {
            RequestEntity request = requests.getAllValues().get(i);
            assertEquals(HttpMethod.POST, request.getMethod());
            assertEquals("/courses", ((RequestEntity.UriTemplateRequestEntity<?>) request).getUriTemplate());
            FromToParamsCourseIds body = (FromToParamsCourseIds) request.getBody();
            assertEquals(from, body.getFrom());
            assertEquals(to, body.getTo());
            assertEquals(i == 0 ? List.of("a", "b") : List.of("c"), body.getCourseIds());
        }
    }

    @Test
    void emptyInputsAvoidRequestsAndFailuresPropagate() {
        assertEquals(List.of(), client.getModuleRecordsForCourseIds(from, to, List.of()));
        assertEquals(List.of(), client.getModuleRecordsForDateRangeAndLearnerIds(from, to, List.of()));
        verifyNoInteractions(http);
        RuntimeException failure = new RuntimeException("service unavailable");
        when(http.executeListRequest(any(), any())).thenThrow(failure);
        assertSame(failure, assertThrows(RuntimeException.class, () -> client.getBookings(from, to)));
        assertSame(failure, assertThrows(RuntimeException.class, () -> client.getModuleRecordsForCourseIds(from, to, List.of("a"))));
        assertSame(failure, assertThrows(RuntimeException.class, () -> client.getModuleRecordsForDateRangeAndLearnerIds(from, to, List.of("a"))));
    }

    @Test
    void eventsCurrentlyFailBecauseFactoryDoesNotSupportTheirType() {
        assertThrows(IllegalTypeException.class, client::getLearnerRecordEvents);
        verifyNoInteractions(http);
    }
}
