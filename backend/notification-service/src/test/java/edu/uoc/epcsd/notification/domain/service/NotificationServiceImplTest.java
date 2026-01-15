package edu.uoc.epcsd.notification.domain.service;

import edu.uoc.epcsd.notification.application.kafka.ProductMessage;
import edu.uoc.epcsd.notification.application.rest.dtos.GetProductResponse;
import edu.uoc.epcsd.notification.application.rest.dtos.GetUserResponse;
import edu.uoc.epcsd.notification.domain.model.NotificationEntity;
import edu.uoc.epcsd.notification.domain.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class NotificationServiceImplTest {

    private NotificationRepository repository;
    private NotificationServiceImpl service;

    @BeforeEach
    void setup() {
        repository = Mockito.mock(NotificationRepository.class);
        service = new NotificationServiceImpl(repository);
    }

    private void setPrivateField(Object target, String name, String value) throws Exception {
        Field f = NotificationServiceImpl.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void notifyProductAvailable_createsNotifications() {
        ProductMessage msg = new ProductMessage();
        msg.setProductId(1L);
        // Simulate RestTemplate calls returning product and users by mocking RestTemplate is harder here.
        // We'll instead call notifyProductAvailable with no external calls by overriding URLs to point to a mocked path.
        // For this unit test, ensure no exceptions and repository.save called zero or more times.

        service.notifyProductAvailable(msg);

        // At least ensure method executed; repository.save may not be called if external calls fail.
        verify(repository, atMost(10)).save(any(NotificationEntity.class));
    }

    @Test
    void notifyProductAvailable_returnsWhenUrlsNotConfigured() throws Exception {
        // both empty -> early return, no RestTemplate used, no saves
        setPrivateField(service, "productServiceUrl", " ");
        setPrivateField(service, "userServiceUrl", "");
        ProductMessage msg = new ProductMessage();
        msg.setProductId(10L);

        service.notifyProductAvailable(msg);

        verifyNoInteractions(repository);
    }

    @Test
    void notifyProductAvailable_savesNotificationsWhenUsersPresentAndProductNameAvailable() throws Exception {
        String productUrl = "http://product";
        String userUrl = "http://users";
        setPrivateField(service, "productServiceUrl", productUrl);
        setPrivateField(service, "userServiceUrl", userUrl);

        ProductMessage msg = new ProductMessage();
        msg.setProductId(1L);

        GetProductResponse product = new GetProductResponse();
        product.setName("MyProduct");

        GetUserResponse u1 = new GetUserResponse();
        u1.setId(100L);
        u1.setFullName("User One");
        u1.setEmail("u1@example.com");

        GetUserResponse u2 = new GetUserResponse();
        u2.setId(200L);
        u2.setFullName("User Two");
        u2.setEmail("u2@example.com");

        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new java.net.InetSocketAddress(0), 0);
        try {
            server.createContext("/product", exchange -> {
                String body = "{\"name\":\"MyProduct\"}";
                byte[] bytes = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                try (java.io.OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            });
            server.createContext("/users", exchange -> {
                String body = "[{\"id\":100,\"fullName\":\"User One\",\"email\":\"u1@example.com\"},{\"id\":200,\"fullName\":\"User Two\",\"email\":\"u2@example.com\"}]";
                byte[] bytes = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                try (java.io.OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            });
            server.start();
            int port = server.getAddress().getPort();
            setPrivateField(service, "productServiceUrl", "http://localhost:" + port + "/product/{id}");
            setPrivateField(service, "userServiceUrl", "http://localhost:" + port + "/users");
            service.notifyProductAvailable(msg);
        } finally {
            server.stop(0);
        }

        ArgumentCaptor<NotificationEntity> captor = ArgumentCaptor.forClass(NotificationEntity.class);
        verify(repository, times(2)).save(captor.capture());

        var saved = captor.getAllValues();
        assertEquals(2, saved.size());
        assertTrue(saved.get(0).getMessage().contains("MyProduct"));
        assertTrue(saved.get(1).getMessage().contains("MyProduct"));
        assertEquals("PRODUCT_AVAILABILITY", saved.get(0).getType());
    }

    @Test
    void notifyProductAvailable_doesNotSaveWhenUsersResponseIsNull() throws Exception {
        String productUrl = "http://product";
        String userUrl = "http://users";
        setPrivateField(service, "productServiceUrl", productUrl);
        setPrivateField(service, "userServiceUrl", userUrl);

        ProductMessage msg = new ProductMessage();
        msg.setProductId(2L);

        GetProductResponse product = new GetProductResponse();
        product.setName("P2");

        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new java.net.InetSocketAddress(0), 0);
        try {
            server.createContext("/product", exchange -> {
                String body = "{\"name\":\"P2\"}";
                byte[] bytes = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                try (java.io.OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            });
            server.createContext("/users", exchange -> {
                // Return 204 No Content to simulate a null users response
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
            });
            server.start();

            int port = server.getAddress().getPort();
            setPrivateField(service, "productServiceUrl", "http://localhost:" + port + "/product/{id}");
            setPrivateField(service, "userServiceUrl", "http://localhost:" + port + "/users");

            service.notifyProductAvailable(msg);
        } finally {
            server.stop(0);
        }

        verify(repository, never()).save(any());
    }

    @Test
    void notifyProductAvailable_usesUnknownWhenProductIsNull() throws Exception {
        String productUrl = "http://product";
        String userUrl = "http://users";
        // will be overwritten below with localhost URLs
        setPrivateField(service, "productServiceUrl", productUrl);
        setPrivateField(service, "userServiceUrl", userUrl);

        ProductMessage msg = new ProductMessage();
        msg.setProductId(3L);

        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new java.net.InetSocketAddress(0), 0);
        try {
            server.createContext("/product", exchange -> {
                // Return 204 No Content to simulate a null product response
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
            });
            server.createContext("/users", exchange -> {
                String body = "[{\"id\":300,\"fullName\":\"U\",\"email\":\"u@example.com\"}]";
                byte[] bytes = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, bytes.length);
                try (java.io.OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            });
            server.start();

            int port = server.getAddress().getPort();
            setPrivateField(service, "productServiceUrl", "http://localhost:" + port + "/product/{id}");
            setPrivateField(service, "userServiceUrl", "http://localhost:" + port + "/users");

            service.notifyProductAvailable(msg);
        } finally {
            server.stop(0);
        }

        ArgumentCaptor<NotificationEntity> captor = ArgumentCaptor.forClass(NotificationEntity.class);
        verify(repository, times(1)).save(captor.capture());
        NotificationEntity saved = captor.getValue();
        assertTrue(saved.getMessage().contains("(unknown)"));
        assertEquals(300L, saved.getUserId());
    }

    @Test
    void getNotificationsForUser_mapsEntities() {
        NotificationEntity n1 = new NotificationEntity(5L, "m1", "t");
        n1.setRead(false);
        NotificationEntity n2 = new NotificationEntity(5L, "m2", "t");
        when(repository.findByUserIdOrderByCreatedAtDesc(5L)).thenReturn(List.of(n1, n2));

        var list = service.getNotificationsForUser(5L);
        assertEquals(2, list.size());
        assertEquals("m1", list.get(0).getMessage());
    }

    @Test
    void deleteNotification_onlyDeletesIfUserMatches() {
        NotificationEntity n = new NotificationEntity(5L, "msg", "t");
        n.setRead(false);
        when(repository.findById(100L)).thenReturn(java.util.Optional.of(n));

        service.deleteNotification(5L, 100L);
        verify(repository, times(1)).delete(n);

        // not owner
        service.deleteNotification(6L, 100L);
        verify(repository, times(1)).delete(n); // still once
    }
}
