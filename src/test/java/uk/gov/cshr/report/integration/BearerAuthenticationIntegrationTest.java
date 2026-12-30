package uk.gov.cshr.report.integration;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BearerAuthenticationIntegrationTest extends IntegrationTestBase {

    @Value("${oauth.jwtKey}")
    private String jwtKey;

    @Test
    void authenticatesSignedTokensAndRejectsInvalidOrInsufficientCredentials() throws Exception {
        MockMvc securityMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        SignedJWT token = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256),
                new JWTClaimsSet.Builder().subject("user").build());
        token.sign(new MACSigner(jwtKey.getBytes(StandardCharsets.UTF_8)));

        securityMvc.perform(get("/api/nonexistent")).andExpect(status().isUnauthorized());
        securityMvc.perform(get("/api/nonexistent").header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
        securityMvc.perform(get("/api/nonexistent").header("Authorization", "Bearer " + token.serialize()))
                .andExpect(status().isNotFound());
        securityMvc.perform(put("/api/report/remove-user-details").header("Authorization", "Bearer " + token.serialize()))
                .andExpect(status().isForbidden());
    }
}
