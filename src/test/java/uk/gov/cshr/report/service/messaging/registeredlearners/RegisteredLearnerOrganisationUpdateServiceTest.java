package uk.gov.cshr.report.service.messaging.registeredlearners;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import uk.gov.cshr.report.service.messaging.registeredlearners.models.RegisteredLearnerDataType;
import uk.gov.cshr.report.service.messaging.registeredlearners.models.RegisteredLearnerOperation;

import java.util.List;

import static org.mockito.Mockito.*;

class RegisteredLearnerOrganisationUpdateServiceTest {

    RegisteredLearnerOrganisationUpdateService messageService = mock(RegisteredLearnerOrganisationUpdateService.class);
    private final List<RegisteredLearnerMessageService<?>> messageServices = List.of(
        messageService
    );

    private final RegisteredLearnerConverterService registeredLearnerConverterService = new RegisteredLearnerConverterService(
            tools.jackson.databind.json.JsonMapper.builder().build(), messageServices
    );

    @Test
    public void testProcessMessage() throws JacksonException {
        String message = """
                {
                    "messageId": "messageId",
                    "messageTimestamp": "2024-01-01T10:00:00.000Z",
                    "metadata": {
                        "operation": "UPDATE",
                        "dataType": "ORGANISATION",
                        "data": [
                            {
                                "organisationId": 1,
                                "organisationName": "Cabinet Office (CO)"
                            },
                            {
                                "organisationId": 2,
                                "organisationName": "Cabinet Office (CO) | Child Org (ChOr)"
                            }
                        ]
                    }
                }
                """;
        when(messageService.matches(RegisteredLearnerOperation.UPDATE, RegisteredLearnerDataType.ORGANISATION)).thenReturn(true);
        registeredLearnerConverterService.processMessage(message);
        verify(messageService, times(1)).process(message);
    }
}
