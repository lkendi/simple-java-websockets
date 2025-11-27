package org.example.chat.service;

import org.example.chat.model.User;
import org.example.chat.repo.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Manual constructor for safety
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new user with a hashed password.
     * @throws IllegalArgumentException if username exists.
     */
    @Transactional
    public void registerUser(String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username '" + username + "' is already taken");
        }

        User user = new User(username, passwordEncoder.encode(password));
        userRepository.save(user);
    }

    /**
     * Helper to check existence without throwing exception (useful for UI checks)
     */
    public boolean userExists(String username) {
        return userRepository.findByUsername(username).isPresent();
    }
}
