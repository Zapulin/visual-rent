package edu.uoc.epcsd.user.domain.service;

import edu.uoc.epcsd.user.domain.User;

import java.util.Optional;

public interface AuthService {

    Optional<User> login(String email, String password);
}
