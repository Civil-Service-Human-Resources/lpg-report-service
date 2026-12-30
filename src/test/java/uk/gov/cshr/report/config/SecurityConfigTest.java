package uk.gov.cshr.report.config;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import uk.gov.cshr.report.config.jwt.CustomJWTConverter;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitWebConfig(SecurityConfigTest.TestConfig.class)
@TestPropertySource(properties = {
        "oauth.jwtKey=01234567890123456789012345678901",
        "management.endpoints.web.base-path=/management"
})
class SecurityConfigTest {
    private static final String KEY = "01234567890123456789012345678901";

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void actuatorIsPublicAndStateless() throws Exception {
        mvc.perform(post("/management/health")).andExpect(status().isOk())
                .andExpect(result -> org.junit.jupiter.api.Assertions.assertNull(result.getRequest().getSession(false)));
    }

    @Test
    void documentationRequiresBasicAuthentication() throws Exception {
        for (String path : List.of("/swagger-ui/index.html", "/v3/api-docs/test")) {
            mvc.perform(get(path)).andExpect(status().isUnauthorized());
            mvc.perform(get(path).with(httpBasic("user", "wrong"))).andExpect(status().isUnauthorized());
            mvc.perform(get(path).with(httpBasic("user", "password"))).andExpect(status().isOk());
        }
    }

    @Test
    void apiRoutesRequireValidBearerToken() throws Exception {
        for (String path : List.of("/bookings/test", "/course-completions/test", "/learner-record/test",
                "/modules/test", "/api/test", "/registered-learners/test")) {
            mvc.perform(get(path)).andExpect(status().isUnauthorized());
            mvc.perform(get(path).header("Authorization", "Bearer invalid")).andExpect(status().isUnauthorized());
            mvc.perform(get(path).with(httpBasic("user", "password"))).andExpect(status().isUnauthorized());
            mvc.perform(get(path).header("Authorization", bearer())).andExpect(status().isOk());
        }
    }

    @Test
    void sensitiveRoutesRequireTheirSpecificAuthorities() throws Exception {
        for (String path : List.of("/course-completions/remove-user-details", "/registered-learners/bulk",
                "/api/report/remove-user-details")) {
            mvc.perform(post(path).header("Authorization", bearer())).andExpect(status().isForbidden());
            mvc.perform(post(path).header("Authorization", bearer("identity_manage_identity"))).andExpect(status().isForbidden());
            mvc.perform(post(path).header("Authorization", bearer("identity_delete"))).andExpect(status().isOk());
        }
        String path = "/registered-learners/deactivate";
        mvc.perform(post(path).header("Authorization", bearer())).andExpect(status().isForbidden());
        mvc.perform(post(path).header("Authorization", bearer("identity_delete"))).andExpect(status().isForbidden());
        mvc.perform(post(path).header("Authorization", bearer("identity_manage_identity"))).andExpect(status().isOk());
    }

    private String bearer(String... authorities) throws Exception {
        SignedJWT token = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256),
                new JWTClaimsSet.Builder().subject("user").claim("authorities", List.of(authorities)).build());
        token.sign(new MACSigner(KEY.getBytes(StandardCharsets.UTF_8)));
        return "Bearer " + token.serialize();
    }

    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    @Import({SecurityConfig.class, CustomJWTConverter.class, TestController.class})
    static class TestConfig {
        @Bean
        UserDetailsService users() {
            return new InMemoryUserDetailsManager(User.withUsername("user").password("{noop}password").roles("USER").build());
        }
    }

    @RestController
    static class TestController {
        @RequestMapping({"/management/**", "/swagger-ui/**", "/v3/api-docs/**", "/bookings/**",
                "/course-completions/**", "/learner-record/**", "/modules/**", "/api/**", "/registered-learners/**"})
        String handle() {
            return "ok";
        }
    }
}