package edu.uoc.epcsd.digital.infrastructure.repository.rest;

import edu.uoc.epcsd.digital.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class UserRepositoryImpl implements UserRepository {

    private final RestTemplate restTemplate;

    @Value("${userService.getUserById.url}")
    private String userServiceUrl;

	@Override
	public boolean findUserByEmail(String email) {

        // Forward cookies from the incoming request
        HttpHeaders headers = new HttpHeaders();
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest currentRequest = attrs.getRequest();
            String cookieHeader = currentRequest.getHeader("Cookie");
            if (cookieHeader != null) {
                headers.add("Cookie", cookieHeader);
            }
        }

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<GetUserResponse> response = restTemplate.exchange(
                userServiceUrl,
                HttpMethod.GET,
                entity,
                GetUserResponse.class,
                email
        );
        if (response.getStatusCode() == HttpStatus.OK) {
            // We assume that a successful response is only returned when the
            // user can be retrieved successfully, and it indeed exists.
            return true;
        }

        if (response.getStatusCode().equals(HttpStatus.NOT_FOUND)) {
            return false;
        }

        throw new RuntimeException("Could not fetch user with email " + email);
    }
}
