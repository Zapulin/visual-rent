package edu.uoc.epcsd.user.infrastructure.repository;

import edu.uoc.epcsd.user.domain.User;
import edu.uoc.epcsd.user.domain.repository.UserRepository;
import edu.uoc.epcsd.user.infrastructure.repository.jpa.UserEntity;
import edu.uoc.epcsd.user.infrastructure.repository.jpa.UserRepositoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@EnableJpaRepositories(basePackages = "edu.uoc.epcsd.user.infrastructure.repository.jpa")
@EntityScan(basePackages = "edu.uoc.epcsd.user.infrastructure.repository.jpa")
@Import(UserRepositoryImpl.class)
class UserRepositoryIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    private int initialCount;

    private List<String> expectedUsersEmails;

    @BeforeEach
    void setUp(){
        initialCount = userRepository.findAllUsers().size();
        expectedUsersEmails = userRepository.findAllUsers().stream().map(User::getEmail).sorted().collect(Collectors.toList());
    }

    @Test
    void findAllUsers_returns_all_users_mapped_to_domain() {
        User u1 = User.builder()
                .fullName("Alice A")
                .email("alice@example.com")
                .password("p1")
                .phoneNumber("111")
                .role("USER")
                .build();

        User u2 = User.builder()
                .fullName("Bob B")
                .email("bob@example.com")
                .password("p2")
                .phoneNumber("222")
                .role("ADMIN")
                .build();

        UserEntity e1 = UserEntity.fromDomain(u1);
        UserEntity e2 = UserEntity.fromDomain(u2);

        entityManager.persistAndFlush(e1);
        entityManager.persistAndFlush(e2);

        List<User> result = userRepository.findAllUsers();
        // compare by email set (order not guaranteed)
        List<String> emails = result.stream().map(User::getEmail).sorted().collect(Collectors.toList());
        expectedUsersEmails.addAll(0, List.of("alice@example.com", "bob@example.com"));

        assertEquals(initialCount + 2, result.size());
        assertEquals(expectedUsersEmails, emails);
    }

    @Test
    void findUserById_present_and_absent() {
        User u = User.builder()
                .fullName("Charlie")
                .email("charlie@example.com")
                .password("p3")
                .phoneNumber("333")
                .role("USER")
                .build();

        UserEntity e = UserEntity.fromDomain(u);
        UserEntity persisted = entityManager.persistFlushFind(e);
        Long id = persisted.getId();
        assertNotNull(id);

        Optional<User> found = userRepository.findUserById(id);
        assertTrue(found.isPresent());
        assertEquals("charlie@example.com", found.get().getEmail());

        Optional<User> notFound = userRepository.findUserById(id + 9999);
        assertFalse(notFound.isPresent());
    }

    @Test
    void findUserByEmail_present_and_absent() {
        User u = User.builder()
                .fullName("Dora")
                .email("dora@example.com")
                .password("p4")
                .phoneNumber("444")
                .role("USER")
                .build();

        UserEntity e = UserEntity.fromDomain(u);
        entityManager.persistAndFlush(e);

        Optional<User> found = userRepository.findUserByEmail("dora@example.com");
        assertTrue(found.isPresent());
        assertEquals("Dora", found.get().getFullName());

        Optional<User> notFound = userRepository.findUserByEmail("missing@example.com");
        assertFalse(notFound.isPresent());
    }

    @Test
    void createUser_persists_and_returns_generated_id() {
        User toCreate = User.builder()
                .fullName("Eve")
                .email("eve@example.com")
                .password("p5")
                .phoneNumber("555")
                .role("USER")
                .build();

        Long generatedId = userRepository.createUser(toCreate);
        assertNotNull(generatedId);

        UserEntity persisted = entityManager.find(UserEntity.class, generatedId);
        assertNotNull(persisted);
        assertEquals("Eve", persisted.getFullName());
        assertEquals("eve@example.com", persisted.getEmail());
        assertEquals("p5", persisted.getPassword());
        assertEquals("555", persisted.getPhoneNumber());
        assertEquals("USER", persisted.getRole());
    }
}
