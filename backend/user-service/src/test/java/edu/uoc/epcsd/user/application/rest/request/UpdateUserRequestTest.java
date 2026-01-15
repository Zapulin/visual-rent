package edu.uoc.epcsd.user.application.rest.request;

import org.junit.jupiter.api.Test;

import javax.validation.constraints.NotBlank;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class UpdateUserRequestTest {

    @Test
    void constructor_and_getters_return_expected_values() {
        String fullName = "John Doe";
        String email = "john@example.com";
        String phoneNumber = "123456789";

        UpdateUserRequest req = new UpdateUserRequest(fullName, email, phoneNumber);

        assertEquals(fullName, req.getFullName());
        assertEquals(email, req.getEmail());
        assertEquals(phoneNumber, req.getPhoneNumber());
    }

    @Test
    void class_is_final_and_has_expected_fields_with_modifiers() throws NoSuchFieldException {
        Class<UpdateUserRequest> cls = UpdateUserRequest.class;

        // class should be final
        assertTrue(Modifier.isFinal(cls.getModifiers()), "UpdateUserRequest should be final");

        // expected fields
        Field fullNameField = cls.getDeclaredField("fullName");
        Field emailField = cls.getDeclaredField("email");
        Field phoneField = cls.getDeclaredField("phoneNumber");

        assertTrue(Modifier.isPrivate(fullNameField.getModifiers()));
        assertTrue(Modifier.isFinal(fullNameField.getModifiers()));

        assertTrue(Modifier.isPrivate(emailField.getModifiers()));
        assertTrue(Modifier.isFinal(emailField.getModifiers()));

        assertTrue(Modifier.isPrivate(phoneField.getModifiers()));
        assertTrue(Modifier.isFinal(phoneField.getModifiers()));
    }

    @Test
    void has_all_args_constructor_with_three_string_parameters() {
        Constructor<?>[] ctors = UpdateUserRequest.class.getDeclaredConstructors();
        boolean found = false;
        for (Constructor<?> c : ctors) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 3
                    && params[0] == String.class
                    && params[1] == String.class
                    && params[2] == String.class) {
                found = true;
                break;
            }
        }
        assertTrue(found, "Expected an all-args constructor with three String parameters");
    }

    @Test
    void fields_have_notblank_annotation() throws NoSuchFieldException {
        Class<UpdateUserRequest> cls = UpdateUserRequest.class;

        Field fullNameField = cls.getDeclaredField("fullName");
        Field emailField = cls.getDeclaredField("email");
        Field phoneField = cls.getDeclaredField("phoneNumber");

        assertNotNull(fullNameField.getAnnotation(NotBlank.class), "fullName should have @NotBlank");
        assertNotNull(emailField.getAnnotation(NotBlank.class), "email should have @NotBlank");
        assertNotNull(phoneField.getAnnotation(NotBlank.class), "phoneNumber should have @NotBlank");
    }
}
