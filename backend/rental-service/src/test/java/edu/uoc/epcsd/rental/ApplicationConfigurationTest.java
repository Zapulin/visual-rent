package edu.uoc.epcsd.rental;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationConfigurationTest {

    @Mock
    private RestTemplateBuilder builder;

    @Mock
    private CorsRegistry corsRegistry;

    @Mock
    private CorsRegistration corsRegistration;

    @Test
    void restTemplate_bean_is_built_from_builder() {
        RestTemplate expected = new RestTemplate();
        when(builder.build()).thenReturn(expected);

        ApplicationConfiguration cfg = new ApplicationConfiguration();
        RestTemplate actual = cfg.restTemplate(builder);

        assertSame(expected, actual);
    }

    @Test
    void addCorsMappings_configures_registry_correctly() {
        when(corsRegistry.addMapping("/**")).thenReturn(corsRegistration);
        when(corsRegistration.allowedOriginPatterns("*")).thenReturn(corsRegistration);
        when(corsRegistration.allowedMethods("*")).thenReturn(corsRegistration);
        when(corsRegistration.allowedHeaders("*")).thenReturn(corsRegistration);
        when(corsRegistration.allowCredentials(true)).thenReturn(corsRegistration);

        ApplicationConfiguration cfg = new ApplicationConfiguration();
        cfg.addCorsMappings(corsRegistry);

        verify(corsRegistry, times(1)).addMapping("/**");
        verify(corsRegistration, times(1)).allowedOriginPatterns("*");
        verify(corsRegistration, times(1)).allowedMethods("*");
        verify(corsRegistration, times(1)).allowedHeaders("*");
        verify(corsRegistration, times(1)).allowCredentials(true);

        // also cover that the configuration implements WebMvcConfigurer
        assertInstanceOf(WebMvcConfigurer.class, cfg);
    }
}
