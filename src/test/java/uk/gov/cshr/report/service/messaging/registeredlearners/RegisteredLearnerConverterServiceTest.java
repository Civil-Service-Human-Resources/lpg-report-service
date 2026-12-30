package uk.gov.cshr.report.service.messaging.registeredlearners;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import uk.gov.cshr.report.service.messaging.registeredlearners.models.RegisteredLearnerDataType;
import uk.gov.cshr.report.service.messaging.registeredlearners.models.RegisteredLearnerOperation;

import java.util.List;

import static org.mockito.Mockito.*;

class RegisteredLearnerConverterServiceTest {

    CreateRegisteredLearnerService messageService = mock(CreateRegisteredLearnerService.class);
    private final List<RegisteredLearnerMessageService<?>> messageServices = List.of(
        messageService
    );

    private RegisteredLearnerConverterService registeredLearnerConverterService = new RegisteredLearnerConverterService(
            tools.jackson.databind.json.JsonMapper.builder().build(), messageServices
    );

    @Test
    public void testProcessMessage() throws JacksonException {
        String message = """
                {
                    "metadata": {
                        "operation": "CREATE",
                        "dataType": "LEARNER_PROFILE",
                        "data": {}
                    }
                }
                """;
        when(messageService.matches(RegisteredLearnerOperation.CREATE, RegisteredLearnerDataType.LEARNER_PROFILE)).thenReturn(true);
        registeredLearnerConverterService.processMessage(message);
        verify(messageService, atMostOnce()).process(message);
    }

}
