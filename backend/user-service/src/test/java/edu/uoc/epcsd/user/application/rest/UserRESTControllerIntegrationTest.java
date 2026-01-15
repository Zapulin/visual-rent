package edu.uoc.epcsd.user.application.rest;

import edu.uoc.epcsd.user.application.rest.request.CreateUserRequest;
import edu.uoc.epcsd.user.domain.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestSecurityConfig.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
class UserRESTControllerIntegrationTest {
    private int initialSize;

    private List<User> expectedUsers;
    HttpHeaders headers;

    @Autowired
    private TestRestTemplate restTemplate;

    @BeforeEach
    void setup() {
        headers = new HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

        ResponseEntity<User[]> initialUsersResponse = restTemplate.getForEntity("/users", User[].class);
        initialSize = initialUsersResponse.getBody() != null ? initialUsersResponse.getBody().length : 0;

        CreateUserRequest createUserRequestBody1 = new CreateUserRequest("John Doe", "john@example.com", "password123", "123456789");
        restTemplate.postForEntity("/users", createUserRequestBody1, Long.class);

        CreateUserRequest createUserRequestBody2 = new CreateUserRequest("Jane Smith", "jane@example.com", "securepass", "987654321");
        restTemplate.postForEntity("/users", createUserRequestBody2, Long.class);

        User user1 = User.builder()
                .fullName("John Doe")
                .email("john@example.com")
                .password("password123")
                .phoneNumber("123456789")
                .build();
        User user2 = User.builder()
                .fullName("Jane Smith")
                .email("jane@example.com")
                .password("securepass")
                .phoneNumber("987654321")
                .build();
        expectedUsers = List.of(user1, user2);
    }

    @Test
    void testGetAllUsers() {
        ResponseEntity<User[]> userResponse = restTemplate.getForEntity("/users", User[].class);

        Assertions.assertTrue(userResponse.getStatusCode().is2xxSuccessful(), "GET /users returned " + userResponse.getStatusCode());
        User[] usersFromRestController = userResponse.getBody();
        Assertions.assertNotNull(usersFromRestController, "GET /users returned empty body with status " + userResponse.getStatusCode());

        Assertions.assertEquals(initialSize + expectedUsers.size(), usersFromRestController.length);

        for (User expectedUser : expectedUsers) {
            boolean found = false;
            for (User fetchedUser : usersFromRestController) {
                if (expectedUser.getEmail().equals(fetchedUser.getEmail())) {
                    found = true;
                    Assertions.assertEquals(expectedUser.getFullName(), fetchedUser.getFullName());
                    Assertions.assertEquals(expectedUser.getEmail(), fetchedUser.getEmail());
                    Assertions.assertEquals(expectedUser.getPassword(), fetchedUser.getPassword());
                    Assertions.assertEquals(expectedUser.getPhoneNumber(), fetchedUser.getPhoneNumber());
                    break;
                }
            }
            Assertions.assertTrue(found, "Expected user with email " + expectedUser.getEmail() + " not found in response");
        }
    }
}
