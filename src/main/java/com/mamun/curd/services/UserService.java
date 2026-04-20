package com.mamun.curd.services;

import com.mamun.curd.models.User;
import com.mamun.curd.repositories.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }

    @CacheEvict(value = {"users", "user"}, allEntries = true)
    public User register(String username, String password, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (email != null && !email.isEmpty() && userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }
        String hashedPassword = hashPassword(password);
        User user = new User(username, hashedPassword, email);
        return userRepository.save(user);
    }

    @CacheEvict(value = {"users", "user"}, allEntries = true)
    public User register(String username, String password, String email, List<String> preferences) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (email != null && !email.isEmpty() && userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }
        String hashedPassword = hashPassword(password);
        User user = new User(username, hashedPassword, email, preferences);
        return userRepository.save(user);
    }

    @CacheEvict(value = {"users", "user"}, allEntries = true)
    public User updateUser(User user) {
        return userRepository.save(user);
    }

    public Optional<User> login(String username, String password) {
        Optional<User> userOpt = findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String hashedPassword = hashPassword(password);
            if (hashedPassword.equals(user.getPassword())) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    @Cacheable(value = "user", key = "'username:' + #username")
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Cacheable(value = "user", key = "'id:' + #id")
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
}
