package edu.uoc.epcsd.user.infrastructure.repository.jpa;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.uoc.epcsd.user.domain.User;
import org.junit.jupiter.api.Test;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class UserEntityTest {

    @Test
    void fromDomain_returns_null_when_input_is_null() {
        assertNull(UserEntity.fromDomain(null));
    }

    @Test
    void fromDomain_maps_all_fields_and_leaves_alerts_null() {
        User domain = User.builder()
                .id(5L)
                .fullName("Alice A")
                .email("alice@uoc.edu")
                .password("secret")
                .phoneNumber("999")
                .role("ADMIN")
                .build();

        UserEntity entity = UserEntity.fromDomain(domain);

        assertNotNull(entity);
        assertEquals(5L, entity.getId());
        assertEquals("Alice A", entity.getFullName());
        assertEquals("alice@uoc.edu", entity.getEmail());
        assertEquals("secret", entity.getPassword());
        assertEquals("999", entity.getPhoneNumber());
        assertEquals("ADMIN", entity.getRole());
        // fromDomain does not populate alerts collection
        assertNull(entity.getAlerts());
    }

    @Test
    void toDomain_maps_all_fields() {
        UserEntity entity = UserEntity.builder()
                .id(7L)
                .fullName("Bob B")
                .email("bob@example.com")
                .password("pwd")
                .phoneNumber("111")
                .role("USER")
                .build();

        User domain = entity.toDomain();

        assertNotNull(domain);
        assertEquals(7L, domain.getId());
        assertEquals("Bob B", domain.getFullName());
        assertEquals("bob@example.com", domain.getEmail());
        assertEquals("pwd", domain.getPassword());
        assertEquals("111", domain.getPhoneNumber());
        assertEquals("USER", domain.getRole());
    }

    @Test
    void equals_and_hashCode_depend_on_id_only() {
        UserEntity a1 = UserEntity.builder()
                .id(100L)
                .fullName("X")
                .email("x@x")
                .password("p")
                .phoneNumber("0")
                .role("R1")
                .build();

        UserEntity a2 = UserEntity.builder()
                .id(100L)
                .fullName("Y") // different fields but same id
                .email("y@y")
                .password("q")
                .phoneNumber("1")
                .role("R2")
                .build();

        UserEntity different = UserEntity.builder()
                .id(101L)
                .fullName("X")
                .email("x@x")
                .password("p")
                .phoneNumber("0")
                .role("R1")
                .build();

        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());

        assertNotEquals(a1, different);
        assertNotEquals(a1.hashCode(), different.hashCode());
    }

    @Test
    void field_annotations_present_and_properties_checked_via_reflection() throws Exception {
        Class<UserEntity> cls = UserEntity.class;

        Field idField = cls.getDeclaredField("id");
        assertNotNull(idField.getAnnotation(Id.class), "id should have @Id");
        assertNotNull(idField.getAnnotation(GeneratedValue.class), "id should have @GeneratedValue");

        Field fullNameField = cls.getDeclaredField("fullName");
        Column colFullName = fullNameField.getAnnotation(Column.class);
        assertNotNull(colFullName, "fullName should have @Column");
        assertEquals("fullName", colFullName.name());
        assertFalse(colFullName.nullable());

        Field emailField = cls.getDeclaredField("email");
        Column colEmail = emailField.getAnnotation(Column.class);
        assertNotNull(colEmail, "email should have @Column");
        assertEquals("email", colEmail.name());
        assertFalse(colEmail.nullable());

        Field passwordField = cls.getDeclaredField("password");
        Column colPassword = passwordField.getAnnotation(Column.class);
        assertNotNull(colPassword, "password should have @Column");
        assertEquals("password", colPassword.name());
        assertFalse(colPassword.nullable());

        Field phoneField = cls.getDeclaredField("phoneNumber");
        Column colPhone = phoneField.getAnnotation(Column.class);
        assertNotNull(colPhone, "phoneNumber should have @Column");
        assertEquals("phoneNumber", colPhone.name());
        assertFalse(colPhone.nullable());

        Field roleField = cls.getDeclaredField("role");
        Column colRole = roleField.getAnnotation(Column.class);
        assertNotNull(colRole, "role should have @Column");
        assertEquals("role", colRole.name());
        assertFalse(colRole.nullable());

        Field alertsField = cls.getDeclaredField("alerts");
        assertNotNull(alertsField.getAnnotation(JsonIgnore.class), "alerts should have @JsonIgnore");
        OneToMany otm = alertsField.getAnnotation(OneToMany.class);
        assertNotNull(otm, "alerts should have @OneToMany");
        assertEquals("user", otm.mappedBy());
        assertTrue(otm.orphanRemoval());
    }
}
