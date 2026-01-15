package edu.uoc.epcsd.rental.infrastructure.repository.rest;

import edu.uoc.epcsd.rental.domain.repository.UserRepository;

import edu.uoc.epcsd.rental.domain.service.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class UserRepositoryImpl implements UserRepository {

    private final RestTemplate restTemplate;

    @Value("${userService.getUserById.url}")
    private String userServiceUrl;

    @Override
    public boolean existsById(Long id) {
        try {
            restTemplate.getForEntity(userServiceUrl, GetUserResponse.class, id);
            return true;
        } catch (Exception e) {
            throw new UserNotFoundException(id);
        }
    }
}
