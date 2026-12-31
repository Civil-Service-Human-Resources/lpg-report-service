package uk.gov.cshr.report.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.mock.http.MockHttpOutputMessage;
import tools.jackson.databind.ObjectMapper;
import uk.gov.cshr.report.exception.CsvUnmarshallingException;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CsvConverterTest {

    private final CsvConverter<Object> converter = new CsvConverter<>(new ObjectMapper());

    @Test
    void writesUnionOfFieldsInFirstSeenOrderWithCsvEscaping() throws Exception {
        Map<String, Object> first = new LinkedHashMap<>();
        first.put("name", "Alice, \"A\"");
        first.put("city", "London");
        Map<String, Object> second = new LinkedHashMap<>();
        second.put("city", "York");
        second.put("age", 42);
        MockHttpOutputMessage output = new MockHttpOutputMessage();

        converter.write(List.of(first, second), null, output);

        assertThat(output.getHeaders().getContentType()).isEqualTo(new MediaType("application", "csv", java.nio.charset.StandardCharsets.UTF_8));
        assertThat(output.getBodyAsString()).isEqualTo("name,city,age\n\"Alice, \"\"A\"\"\",London,\n,York,42\n");
    }

    @Test
    void wrapsFieldSerializationFailures() {
        Map<String, Object> recursive = new LinkedHashMap<>();
        recursive.put("self", recursive);

        assertThatThrownBy(() -> converter.write(List.of(recursive), MediaType.parseMediaType("application/csv"), new MockHttpOutputMessage()))
                .isInstanceOf(CsvUnmarshallingException.class)
                .hasMessage("Error reading object fields");
    }

    @Test
    void wrapsOutputFailures() throws Exception {
        HttpOutputMessage output = mock(HttpOutputMessage.class);
        when(output.getBody()).thenThrow(new IOException("failed"));

        assertThatThrownBy(() -> converter.writeInternal(List.of(Map.of("name", "Alice")), output))
                .isInstanceOf(CsvUnmarshallingException.class)
                .hasMessage("Unable to write CSV output")
                .hasCauseInstanceOf(IOException.class);
    }
}