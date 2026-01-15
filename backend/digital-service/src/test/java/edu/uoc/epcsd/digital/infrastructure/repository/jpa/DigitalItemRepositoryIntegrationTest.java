package edu.uoc.epcsd.digital.infrastructure.repository.jpa;

import edu.uoc.epcsd.digital.ApplicationConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class DigitalItemRepositoryIntegrationTest {

    @Test
    void restTemplateBean_usesBuilderBuildAndReturnsRestTemplate() {
        RestTemplateBuilder builder = mock(RestTemplateBuilder.class);
        RestTemplate rt = new RestTemplate();
        when(builder.build()).thenReturn(rt);

        ApplicationConfiguration cfg = new ApplicationConfiguration();
        RestTemplate result = cfg.restTemplate(builder);

        assertSame(rt, result);
        verify(builder, times(1)).build();
    }

    @Test
    void addCorsMappings_configuresRegistryWithExpectedValues() {
        CorsRegistry registry = mock(CorsRegistry.class);
        CorsRegistration registration = mock(CorsRegistration.class);

        when(registry.addMapping("/**")).thenReturn(registration);
        when(registration.allowedOriginPatterns("*")).thenReturn(registration);
        when(registration.allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")).thenReturn(registration);
        when(registration.allowedHeaders("*")).thenReturn(registration);
        when(registration.allowCredentials(true)).thenReturn(registration);

        ApplicationConfiguration cfg = new ApplicationConfiguration();
        cfg.addCorsMappings(registry);

        verify(registry, times(1)).addMapping("/**");
        verify(registration, times(1)).allowedOriginPatterns("*");
        verify(registration, times(1)).allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
        verify(registration, times(1)).allowedHeaders("*");
        verify(registration, times(1)).allowCredentials(true);
    }
}
