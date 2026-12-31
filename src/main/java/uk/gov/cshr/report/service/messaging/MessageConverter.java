package uk.gov.cshr.report.service.messaging;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import uk.gov.cshr.report.service.messaging.model.IMessageMetadata;
import uk.gov.cshr.report.service.messaging.model.Message;

@Component
@Slf4j
public class MessageConverter {

    private final ObjectMapper objectMapper;

    public MessageConverter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public <T extends IMessageMetadata> Message<T> convert(String message, TypeReference<Message<T>> typeReference){
        try {
            log.debug("Message received: '{}'", message);
            return objectMapper.readValue(message, typeReference);
        } catch (JacksonException e) {
            log.error("Error converting message to object: {}", e.toString());
            throw new RuntimeException(e);
        }
    }

}
