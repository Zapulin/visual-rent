package edu.uoc.epcsd.user.application.rest.request;

import org.junit.jupiter.api.Test;

import javax.validation.constraints.NotBlank;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class CreateUserRequestTest {

    @Test
    void constructor_and_getters_return_expected_values() {
        String fullName = "John Doe";
        String email = "john@example.com";
        String password = "secret";
        String phoneNumber = "123456789";

        CreateUserRequest req = new CreateUserRequest(fullName, email, password, phoneNumber);

        assertEquals(fullName, req.getFullName());
        assertEquals(email, req.getEmail());
        assertEquals(password, req.getPassword());
        assertEquals(phoneNumber, req.getPhoneNumber());
    }

    @Test
    void class_is_final_and_has_expected_fields_with_modifiers() throws NoSuchFieldException {
        Class<CreateUserRequest> cls = CreateUserRequest.class;

        // class should be final
        assertTrue(Modifier.isFinal(cls.getModifiers()), "CreateUserRequest should be final");

        // expected fields
        Field fullNameField = cls.getDeclaredField("fullName");
        Field emailField = cls.getDeclaredField("email");
        Field passwordField = cls.getDeclaredField("password");
        Field phoneField = cls.getDeclaredField("phoneNumber");

        assertTrue(Modifier.isPrivate(fullNameField.getModifiers()));
        assertTrue(Modifier.isFinal(fullNameField.getModifiers()));

        assertTrue(Modifier.isPrivate(emailField.getModifiers()));
        assertTrue(Modifier.isFinal(emailField.getModifiers()));

        assertTrue(Modifier.isPrivate(passwordField.getModifiers()));
        assertTrue(Modifier.isFinal(passwordField.getModifiers()));

        assertTrue(Modifier.isPrivate(phoneField.getModifiers()));
        assertTrue(Modifier.isFinal(phoneField.getModifiers()));
    }

    @Test
    void has_all_args_constructor_with_four_string_parameters() {
        Constructor<?>[] ctors = CreateUserRequest.class.getDeclaredConstructors();
        boolean found = false;
        for (Constructor<?> c : ctors) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 4
                    && params[0] == String.class
                    && params[1] == String.class
                    && params[2] == String.class
                    && params[3] == String.class) {
                found = true;
                break;
            }
        }
        assertTrue(found, "Expected an all-args constructor with four String parameters");
    }

    @Test
    void fields_have_notblank_annotation() throws NoSuchFieldException {
        Class<CreateUserRequest> cls = CreateUserRequest.class;

        Field fullNameField = cls.getDeclaredField("fullName");
        Field emailField = cls.getDeclaredField("email");
        Field passwordField = cls.getDeclaredField("password");
        Field phoneField = cls.getDeclaredField("phoneNumber");

        assertNotNull(fullNameField.getAnnotation(NotBlank.class), "fullName should have @NotBlank");
        assertNotNull(emailField.getAnnotation(NotBlank.class), "email should have @NotBlank");
        assertNotNull(passwordField.getAnnotation(NotBlank.class), "password should have @NotBlank");
        assertNotNull(phoneField.getAnnotation(NotBlank.class), "phoneNumber should have @NotBlank");
    }
}
