package edu.uoc.epcsd.user.application.rest;

import edu.uoc.epcsd.user.application.rest.request.CreateUserRequest;
import edu.uoc.epcsd.user.application.rest.request.UpdateUserRequest;
import edu.uoc.epcsd.user.application.rest.response.GetUserResponse;
import edu.uoc.epcsd.user.domain.User;
import edu.uoc.epcsd.user.domain.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.net.URI;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRESTControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserRESTController controller;

    @Test
    void getAllUsers_returns_service_list() {
        User u1 = User.builder().id(1L).email("a@x").fullName("A").build();
        User u2 = User.builder().id(2L).email("b@x").fullName("B").build();
        when(userService.findAllUsers()).thenReturn(Arrays.asList(u1, u2));

        List<User> res = controller.getAllUsers();

        assertNotNull(res);
        assertEquals(2, res.size());
        assertSame(u1, res.get(0));
        assertSame(u2, res.get(1));
        verify(userService).findAllUsers();
    }

    @Test
    void getUserById_found_and_notFound() {
        User u = User.builder().id(10L).email("found@x").fullName("Found").build();
        when(userService.findUserById(10L)).thenReturn(Optional.of(u));
        when(userService.findUserById(20L)).thenReturn(Optional.empty());

        ResponseEntity<GetUserResponse> found = controller.getUserById(10L);
        assertEquals(200, found.getStatusCodeValue());
        GetUserResponse body = found.getBody();
        assertNotNull(body);
        assertEquals(10L, body.getId());
        assertEquals("found@x", body.getEmail());

        ResponseEntity<GetUserResponse> notFound = controller.getUserById(20L);
        assertEquals(404, notFound.getStatusCodeValue());
        assertNull(notFound.getBody());

        verify(userService, times(2)).findUserById(anyLong());
    }

    @Test
    void getUserByEmail_found_and_notFound() {
        User u = User.builder().id(11L).email("email@x").fullName("E").build();
        when(userService.findUserByEmail("email@x")).thenReturn(Optional.of(u));
        when(userService.findUserByEmail("no@x")).thenReturn(Optional.empty());

        ResponseEntity<GetUserResponse> found = controller.getUserByEmail("email@x");
        assertEquals(200, found.getStatusCodeValue());
        assertNotNull(found.getBody());
        assertEquals("email@x", found.getBody().getEmail());

        ResponseEntity<GetUserResponse> notFound = controller.getUserByEmail("no@x");
        assertEquals(404, notFound.getStatusCodeValue());
        assertNull(notFound.getBody());

        verify(userService, times(2)).findUserByEmail(anyString());
    }

    @Test
    void createUser_success_returns_created_with_location_and_body() {
        CreateUserRequest req = new CreateUserRequest("New User", "new@x", "pwd", "phone");
        when(userService.createUser(any(User.class))).thenReturn(77L);

        MockHttpServletRequest servletRequest = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(servletRequest));
        try {
            ResponseEntity<Long> resp = controller.createUser(req);

            assertEquals(201, resp.getStatusCodeValue());
            assertEquals(77L, resp.getBody());
            URI location = resp.getHeaders().getLocation();
            assertNotNull(location);
            assertTrue(location.toString().endsWith("/77"));

            ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
            verify(userService).createUser(captor.capture());
            User passed = captor.getValue();
            assertEquals("new@x", passed.getEmail());
            assertEquals("New User", passed.getFullName());
            assertEquals("phone", passed.getPhoneNumber());
            assertEquals("pwd", passed.getPassword());
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void getUsersToAlert_returns_users_array_and_calls_service() {
        Long productId = 5L;
        LocalDate availableOnDate = LocalDate.of(2025, 1, 15);

        User u1 = User.builder().id(101L).email("u1@x").fullName("U1").build();
        User u2 = User.builder().id(102L).email("u2@x").fullName("U2").build();

        when(userService.getUsersToAlert(productId, availableOnDate))
                .thenReturn(new LinkedHashSet<>(Arrays.asList(u1, u2)));

        ResponseEntity<GetUserResponse[]> resp = controller.getUsersToAlert(productId, availableOnDate);

        assertEquals(200, resp.getStatusCodeValue());
        GetUserResponse[] body = resp.getBody();
        assertNotNull(body);
        assertEquals(2, body.length);
        assertEquals(101L, body[0].getId());
        assertEquals("u1@x", body[0].getEmail());
        assertEquals("U1", body[0].getFullName());
        assertEquals(102L, body[1].getId());
        assertEquals("u2@x", body[1].getEmail());
        assertEquals("U2", body[1].getFullName());

        verify(userService).getUsersToAlert(productId, availableOnDate);
    }

    @Test
    void updateUser_calls_service_and_returns_ok() {
        Long userId = 33L;
        UpdateUserRequest updateReq = new UpdateUserRequest("Updated Name", "updated@x", "9999");

        ResponseEntity<Void> resp = controller.updateUser(userId, updateReq);

        assertEquals(200, resp.getStatusCodeValue());
        assertNull(resp.getBody());

        verify(userService).updateUser(userId, "Updated Name", "updated@x", "9999");
    }
}
