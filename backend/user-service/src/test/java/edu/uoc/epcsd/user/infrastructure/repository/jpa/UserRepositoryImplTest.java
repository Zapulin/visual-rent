package edu.uoc.epcsd.user.infrastructure.repository.jpa;

import edu.uoc.epcsd.user.domain.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRepositoryImplTest {

    @Mock
    SpringDataUserRepository jpaRepository;

    @InjectMocks
    UserRepositoryImpl repository;

    @Test
    void findAllUsers_maps_entities_to_domain_list() {
        UserEntity entity = mock(UserEntity.class);
        User domain = User.builder()
                .id(1L)
                .fullName("Name")
                .email("e@example.com")
                .password("p")
                .phoneNumber("123")
                .role("USER")
                .build();

        when(entity.toDomain()).thenReturn(domain);
        when(jpaRepository.findAll()).thenReturn(List.of(entity));

        List<User> result = repository.findAllUsers();

        assertEquals(1, result.size());
        assertSame(domain, result.get(0));
        verify(jpaRepository).findAll();
    }

    @Test
    void findUserById_present_and_absent() {
        Long id = 10L;
        UserEntity entity = mock(UserEntity.class);
        User domain = User.builder().id(id).build();
        when(entity.toDomain()).thenReturn(domain);

        when(jpaRepository.findById(id)).thenReturn(Optional.of(entity));
        Optional<User> present = repository.findUserById(id);
        assertTrue(present.isPresent());
        assertSame(domain, present.get());
        verify(jpaRepository).findById(id);

        when(jpaRepository.findById(id)).thenReturn(Optional.empty());
        Optional<User> absent = repository.findUserById(id);
        assertFalse(absent.isPresent());
        verify(jpaRepository, times(2)).findById(id);
    }

    @Test
    void findUserByEmail_present_and_absent() {
        String email = "user@example.com";
        UserEntity entity = mock(UserEntity.class);
        User domain = User.builder().id(3L).email(email).build();
        when(entity.toDomain()).thenReturn(domain);

        when(jpaRepository.findUserEntityByEmail(email)).thenReturn(Optional.of(entity));
        Optional<User> present = repository.findUserByEmail(email);
        assertTrue(present.isPresent());
        assertSame(domain, present.get());
        verify(jpaRepository).findUserEntityByEmail(email);

        when(jpaRepository.findUserEntityByEmail(email)).thenReturn(Optional.empty());
        Optional<User> absent = repository.findUserByEmail(email);
        assertFalse(absent.isPresent());
        verify(jpaRepository, times(2)).findUserEntityByEmail(email);
    }

    @Test
    void createUser_saves_mapped_entity_and_returns_id() {
        User domainInput = User.builder()
                .fullName("Alice")
                .email("alice@example.com")
                .password("secret")
                .phoneNumber("999")
                .role("USER")
                .build();

        UserEntity saved = new UserEntity();
        saved.setId(555L);

        when(jpaRepository.save(any(UserEntity.class))).thenReturn(saved);

        Long id = repository.createUser(domainInput);

        assertEquals(555L, id);

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(jpaRepository).save(captor.capture());
        UserEntity passed = captor.getValue();

        assertEquals("Alice", passed.getFullName());
        assertEquals("alice@example.com", passed.getEmail());
        assertEquals("secret", passed.getPassword());
        assertEquals("999", passed.getPhoneNumber());
        assertEquals("USER", passed.getRole());
    }

    @Test
    void updateUser_maps_domain_to_entity_and_calls_save_with_id() {
        User domainInput = User.builder()
                .id(42L)
                .fullName("Bob")
                .email("bob@example.com")
                .password("pw")
                .phoneNumber("111")
                .role("ADMIN")
                .build();

        when(jpaRepository.save(any(UserEntity.class))).thenReturn(new UserEntity());

        repository.updateUser(domainInput);

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(jpaRepository).save(captor.capture());
        UserEntity passed = captor.getValue();

        assertEquals(42L, passed.getId());
        assertEquals("Bob", passed.getFullName());
        assertEquals("bob@example.com", passed.getEmail());
        assertEquals("pw", passed.getPassword());
        assertEquals("111", passed.getPhoneNumber());
        assertEquals("ADMIN", passed.getRole());
    }

    @Test
    void updateUser_maps_domain_to_entity_and_calls_save_without_id() {
        User domainInput = User.builder()
                .fullName("Carol")
                .email("carol@example.com")
                .password("pwd")
                .phoneNumber("222")
                .role("USER")
                .build();

        UserEntity saved = new UserEntity();
        saved.setId(777L);
        when(jpaRepository.save(any(UserEntity.class))).thenReturn(saved);

        repository.updateUser(domainInput);

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(jpaRepository).save(captor.capture());
        UserEntity passed = captor.getValue();

        assertNull(passed.getId());
        assertEquals("Carol", passed.getFullName());
        assertEquals("carol@example.com", passed.getEmail());
        assertEquals("pwd", passed.getPassword());
        assertEquals("222", passed.getPhoneNumber());
        assertEquals("USER", passed.getRole());
    }
}
