package uk.gov.cshr.report.client;

import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class HttpClientTest {
    @Test
    void preservesTemplatesHeadersBodiesAndGenericResponses() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://example.test");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        HttpClient client = new HttpClient(builder.build());
        server.expect(once(), requestTo("https://example.test/items/123"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Test", "value"))
                .andExpect(content().string("{\"name\":\"item\"}"))
                .andRespond(withSuccess("{\"first\":{\"name\":\"result\"}}", MediaType.APPLICATION_JSON));

        var request = RequestEntity.post("/items/{id}", 123).header("X-Test", "value")
                .contentType(MediaType.APPLICATION_JSON).body(Map.of("name", "item"));
        Map<String, Map<String, String>> result = client.executeMapRequest(request, new ParameterizedTypeReference<>() {});
        assertEquals("result", result.get("first").get("name"));
        server.verify();
    }

    @Test
    void supportsAbsoluteUrisListsAndErrors() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://example.test");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        HttpClient client = new HttpClient(builder.build());
        server.expect(requestTo("https://other.test/items"))
                .andRespond(withSuccess("[\"one\",\"two\"]", MediaType.APPLICATION_JSON));
        server.expect(requestTo("https://example.test/missing"))
                .andRespond(withResourceNotFound());

        assertEquals(List.of("one", "two"), client.executeListRequest(
                RequestEntity.get(URI.create("https://other.test/items")).build(), new ParameterizedTypeReference<>() {}));
        assertThrows(HttpClientErrorException.NotFound.class, () -> client.executeRequest(
                RequestEntity.get("/missing").build(), String.class));
        server.verify();
    }

    @Test
    void supportsNamedVariablesTypedBodiesAndClassResponses() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://example.test");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        HttpClient client = new HttpClient(builder.build());
        server.expect(requestTo("https://example.test/items/123"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("[\"one\",\"two\"]"))
                .andRespond(withSuccess("done", MediaType.TEXT_PLAIN));

        var request = RequestEntity.method(HttpMethod.POST, "/items/{id}", Map.of("id", 123))
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of("one", "two"), new ParameterizedTypeReference<List<String>>() {}.getType());
        assertEquals("done", client.executeRequest(request, String.class));
        server.verify();
    }

    @Test
    void propagatesErrorsForMapAndListRequests() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://example.test");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        HttpClient client = new HttpClient(builder.build());
        server.expect(requestTo("https://example.test/map")).andRespond(withBadRequest());
        server.expect(requestTo("https://example.test/list")).andRespond(withResourceNotFound());

        assertThrows(HttpClientErrorException.BadRequest.class, () -> client.executeMapRequest(
                RequestEntity.post("/map").body("payload"), new ParameterizedTypeReference<Map<String, String>>() {}));
        assertThrows(HttpClientErrorException.NotFound.class, () -> client.executeListRequest(
                RequestEntity.get("/list").build(), new ParameterizedTypeReference<List<String>>() {}));
        server.verify();
    }
}
