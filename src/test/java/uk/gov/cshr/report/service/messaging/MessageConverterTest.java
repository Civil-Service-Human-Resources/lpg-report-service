package uk.gov.cshr.report.service.messaging;

import org.junit.jupiter.api.Test;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.cshr.report.service.messaging.model.IMessageMetadata;
import uk.gov.cshr.report.service.messaging.model.Message;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MessageConverterTest {

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final MessageConverter converter = new MessageConverter(mapper);

    @Test
    void convertsAndSerializesEnvelopeWithDatesAndTypedMetadata() {
        String json = """
                {"messageId":"123","messageTimestamp":"2024-01-01T10:00:00",
                 "metadata":{"value":"example"}}
                """;
        Message<TestMetadata> message = converter.convert(json, new TypeReference<>() {});

        assertEquals("123", message.getMessageId());
        assertEquals(LocalDateTime.of(2024, 1, 1, 10, 0), message.getMessageTimestamp());
        assertEquals("example", message.getMetadata().value);
        String serialized = mapper.writeValueAsString(message);
        assertEquals("2024-01-01T10:00:00", mapper.readTree(serialized).get("messageTimestamp").asString());
        assertFalse(mapper.readTree(serialized).get("metadata").has("queue"));
        assertEquals(message.getMessageTimestamp(), converter.convert(serialized,
                new TypeReference<Message<TestMetadata>>() {}).getMessageTimestamp());
    }

    @Test
    void acceptsUtcTimestampFromExistingMessages() {
        Message<TestMetadata> message = converter.convert(
                "{\"messageTimestamp\":\"2024-01-01T10:00:00.000Z\"}",
                new TypeReference<Message<TestMetadata>>() {});
        assertEquals(LocalDateTime.of(2024, 1, 1, 10, 0), message.getMessageTimestamp());
    }

    @Test
    void rejectsMalformedJsonAndInvalidDates() {
        assertThrows(RuntimeException.class, () -> converter.convert("{", new TypeReference<Message<TestMetadata>>() {}));
        assertThrows(RuntimeException.class, () -> converter.convert(
                "{\"messageTimestamp\":\"not-a-date\"}", new TypeReference<Message<TestMetadata>>() {}));
    }

    public static class TestMetadata implements IMessageMetadata {
        public String value;

        @Override
        public String getQueue() {
            return "test";
        }
    }
}