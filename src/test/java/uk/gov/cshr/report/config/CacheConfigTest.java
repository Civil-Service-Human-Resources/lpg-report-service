package uk.gov.cshr.report.config;

import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import uk.gov.cshr.report.Application;
import uk.gov.cshr.report.client.identity.oauth.OAuthClient;
import uk.gov.cshr.report.domain.identity.OAuthToken;
import uk.gov.cshr.report.service.IdentityService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CacheConfigTest {
    @Test
    void discoversCacheConfigurationAndCachesUntilEvicted() {
        var scanner = new ClassPathScanningCandidateComponentProvider(true);
        assertTrue(scanner.findCandidateComponents(Application.class.getPackageName()).stream()
                .anyMatch(bean -> CacheConfig.class.getName().equals(bean.getBeanClassName())));

        OAuthClient client = mock(OAuthClient.class);
        OAuthToken first = new OAuthToken();
        first.setExpiresIn(60);
        OAuthToken second = new OAuthToken();
        second.setExpiresIn(60);
        when(client.getAccessToken()).thenReturn(first, second);

        try (var context = new AnnotationConfigApplicationContext()) {
            context.register(CacheConfig.class, IdentityService.class);
            context.registerBean(OAuthClient.class, () -> client);
            context.registerBean(CacheManager.class, () -> new ConcurrentMapCacheManager());
            context.refresh();

            IdentityService service = context.getBean(IdentityService.class);
            assertSame(first, service.getCachedOAuthServiceToken());
            assertNotNull(first.getExpiryDateTime());
            assertSame(first, service.getCachedOAuthServiceToken());
            verify(client, times(1)).getAccessToken();

            service.removeServiceTokenFromCache();
            assertSame(second, service.getCachedOAuthServiceToken());
            assertSame(second, service.getCachedOAuthServiceToken());
            verify(client, times(2)).getAccessToken();
        }
    }
}
