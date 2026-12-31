package uk.gov.cshr.report.client.identity.oauth;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OAuthTokenRequestBodyTest {
    private final ObjectMapper mapper = new JsonMapper();

    @Test
    void serializesGrantTypeUsingOAuthFieldName() throws Exception {
        OAuthTokenRequestBody body = new OAuthTokenRequestBody("client_credentials");
        assertEquals("{\"grant_type\":\"client_credentials\"}", mapper.writeValueAsString(body));
    }

    @Test
    void deserializesGrantTypeAndIgnoresUnknownFields() throws Exception {
        OAuthTokenRequestBody body = mapper.readValue(
                "{\"grant_type\":\"client_credentials\",\"unknown\":true}", OAuthTokenRequestBody.class);
        assertEquals("client_credentials", body.getGrantType());
        assertNull(mapper.readValue("{}", OAuthTokenRequestBody.class).getGrantType());
    }
}
