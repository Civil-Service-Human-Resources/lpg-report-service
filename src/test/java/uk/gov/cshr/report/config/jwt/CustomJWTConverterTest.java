package uk.gov.cshr.report.config.jwt;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.assertj.core.api.Assertions.assertThat;

class CustomJWTConverterTest {
    private final CustomJWTConverter converter = new CustomJWTConverter();

    @Test
    void returnsNoAuthoritiesForMissingOrEmptyClaims() {
        assertThat(converter.convert(jwt(Map.of("sub", "user")))).isEmpty();
        assertThat(converter.convert(jwt(Map.of("authorities", List.of(), "scope", List.of(), "scopes", List.of()))))
                .isEmpty();
    }

    @Test
    void combinesAllClaimsUppercasesAndDeduplicatesAuthorities() {
        Jwt jwt = jwt(Map.of("authorities", List.of("read", "admin"),
                "scope", List.of("write", "READ"), "scopes", List.of("execute", "Admin")));

        assertThat(converter.convert(jwt)).containsExactlyInAnyOrder(
                new SimpleGrantedAuthority("READ"), new SimpleGrantedAuthority("ADMIN"),
                new SimpleGrantedAuthority("WRITE"), new SimpleGrantedAuthority("EXECUTE"));
    }

    @Test
    void rejectsBlankAuthority() {
        assertThrows(IllegalArgumentException.class, () -> converter.convert(jwt(Map.of("scope", List.of("")))));
    }

    @Test
    void composesWithAnotherConverter() {
        var composed = converter.andThen(authorities -> authorities.stream().map(GrantedAuthority::getAuthority).toList());

        assertEquals(List.of("READ"), composed.convert(jwt(Map.of("authorities", List.of("read")))));
    }

    private Jwt jwt(Map<String, Object> claims) {
        return Jwt.withTokenValue("token").header("alg", "none").claims(values -> values.putAll(claims)).build();
    }
}