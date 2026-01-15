package edu.uoc.epcsd.user.application.rest.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.junit.jupiter.api.Test;

import javax.validation.constraints.NotNull;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CreateAlertRequestTest {

    @Test
    void constructor_and_getters_return_expected_values() {
        Long productId = 10L;
        Long userId = 20L;
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 1, 31);

        CreateAlertRequest req = new CreateAlertRequest(productId, userId, from, to);

        assertEquals(productId, req.getProductId());
        assertEquals(userId, req.getUserId());
        assertEquals(from, req.getFrom());
        assertEquals(to, req.getTo());
    }

    @Test
    void class_is_final_and_has_four_fields_with_expected_modifiers() throws NoSuchFieldException {
        Class<CreateAlertRequest> cls = CreateAlertRequest.class;

        // class should be final
        assertTrue(Modifier.isFinal(cls.getModifiers()), "CreateAlertRequest should be final");

        // there must be exactly these fields and they should be private and final
        Field productIdField = cls.getDeclaredField("productId");
        Field userIdField = cls.getDeclaredField("userId");
        Field fromField = cls.getDeclaredField("from");
        Field toField = cls.getDeclaredField("to");

        assertTrue(Modifier.isPrivate(productIdField.getModifiers()));
        assertTrue(Modifier.isFinal(productIdField.getModifiers()));

        assertTrue(Modifier.isPrivate(userIdField.getModifiers()));
        assertTrue(Modifier.isFinal(userIdField.getModifiers()));

        assertTrue(Modifier.isPrivate(fromField.getModifiers()));
        assertTrue(Modifier.isFinal(fromField.getModifiers()));

        assertTrue(Modifier.isPrivate(toField.getModifiers()));
        assertTrue(Modifier.isFinal(toField.getModifiers()));
    }

    @Test
    void has_single_all_args_constructor_with_expected_parameter_types() {
        Constructor<?>[] ctors = CreateAlertRequest.class.getDeclaredConstructors();
        // Lombok @AllArgsConstructor should produce one constructor (or at least one that matches signature)
        boolean found = false;
        for (Constructor<?> c : ctors) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 4
                    && params[0] == Long.class
                    && params[1] == Long.class
                    && params[2] == LocalDate.class
                    && params[3] == LocalDate.class) {
                found = true;
                break;
            }
        }
        assertTrue(found, "Expected an all-args constructor with (Long, Long, LocalDate, LocalDate)");
    }

    @Test
    void fields_have_notnull_and_jsonformat_annotations_with_expected_pattern() throws NoSuchFieldException {
        Class<CreateAlertRequest> cls = CreateAlertRequest.class;

        Field productIdField = cls.getDeclaredField("productId");
        Field userIdField = cls.getDeclaredField("userId");
        Field fromField = cls.getDeclaredField("from");
        Field toField = cls.getDeclaredField("to");

        // NotNull must be present on all fields
        assertNotNull(productIdField.getAnnotation(NotNull.class), "productId should have @NotNull");
        assertNotNull(userIdField.getAnnotation(NotNull.class), "userId should have @NotNull");
        assertNotNull(fromField.getAnnotation(NotNull.class), "from should have @NotNull");
        assertNotNull(toField.getAnnotation(NotNull.class), "to should have @NotNull");

        // from and to must have JsonFormat with the expected pattern
        JsonFormat jfFrom = fromField.getAnnotation(JsonFormat.class);
        JsonFormat jfTo = toField.getAnnotation(JsonFormat.class);

        assertNotNull(jfFrom, "from should have @JsonFormat");
        assertEquals("dd-MM-yyyy", jfFrom.pattern(), "from JsonFormat pattern mismatch");

        assertNotNull(jfTo, "to should have @JsonFormat");
        assertEquals("dd-MM-yyyy", jfTo.pattern(), "to JsonFormat pattern mismatch");
    }
}
