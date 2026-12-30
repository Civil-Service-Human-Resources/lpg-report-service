package uk.gov.cshr.report.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.mock.http.MockHttpOutputMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class WebMvcConfigTest {

    @Test
    void appendsCsvConverterAfterDefaultConverters() throws Exception {
        List<HttpMessageConverter<?>> defaults = new ArrayList<>();
        HttpMessageConverters.forServer().registerDefaults().build().forEach(defaults::add);

        HttpMessageConverters.ServerBuilder builder = HttpMessageConverters.forServer().registerDefaults();
        new WebMvcConfig(new ObjectMapper()).configureMessageConverters(builder);
        List<HttpMessageConverter<?>> converters = new ArrayList<>();
        builder.build().forEach(converters::add);

        assertThat(converters).hasSize(defaults.size() + 1);
        assertThat(converters.subList(0, defaults.size()))
                .extracting(Object::getClass)
                .containsExactlyElementsOf(defaults.stream().map(Object::getClass).toList());
        assertThat(converters.getLast()).isInstanceOf(CsvConverter.class);

        @SuppressWarnings("unchecked")
        HttpMessageConverter<Object> csv = (HttpMessageConverter<Object>) converters.getLast();
        assertThat(csv.canWrite(List.class, MediaType.parseMediaType("application/csv"))).isTrue();
        MockHttpOutputMessage output = new MockHttpOutputMessage();
        csv.write(List.of(Map.of("name", "Alice")), MediaType.parseMediaType("application/csv"), output);
        assertThat(output.getBodyAsString()).isEqualTo("name\nAlice\n");
    }
}