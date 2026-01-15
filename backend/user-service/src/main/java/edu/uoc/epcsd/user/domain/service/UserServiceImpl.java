package edu.uoc.epcsd.user.domain.service;

import edu.uoc.epcsd.user.domain.User;
import edu.uoc.epcsd.user.domain.repository.AlertRepository;
import edu.uoc.epcsd.user.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AlertRepository alertRepository;

    // Correu de la UOC
    private static final Pattern UOC_EMAIL_REGEX = Pattern.compile("^.+@uoc\\.edu$");

    @Override
    public List<User> findAllUsers() {
        return userRepository.findAllUsers();
    }

    @Override
    public Optional<User> findUserById(Long id) {
        return userRepository.findUserById(id);
    }

    @Override
    public Optional<User> findUserByEmail(String email) {
        return userRepository.findUserByEmail(email);
    }

    @Override
    public Long createUser(User user) {

        // Assignacio de rol automatica
        String assignedRole = isUocEmail(user.getEmail()) ? "ADMIN" : "USER";

        // He Creat un nou objecte User amb el rol aplicat
        User userWithRole = User.builder()
                .fullName(user.getFullName())
                .email(user.getEmail())
                .password(user.getPassword())
                .phoneNumber(user.getPhoneNumber())
                .role(assignedRole)
                .build();

        return userRepository.createUser(userWithRole);
    }

    private boolean isUocEmail(String email) {
        return UOC_EMAIL_REGEX.matcher(email).matches();
    }

    @Override
    public Set<User> getUsersToAlert(Long productId, LocalDate availableOnDate) {
        return alertRepository.findAlertsByProductAndDate(productId, availableOnDate).stream()
                .map(alert -> userRepository.findUserById(alert.getUserId()).get())
                .collect(Collectors.toSet());
    }

    @Override
    public void updateUser(Long userId, String fullName, String email, String phoneNumber) {
        User user = userRepository.findUserById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);

        userRepository.updateUser(user);
    }
}
