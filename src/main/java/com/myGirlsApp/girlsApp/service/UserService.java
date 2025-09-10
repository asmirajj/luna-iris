package com.myGirlsApp.girlsApp.service;

import com.myGirlsApp.girlsApp.model.User;
import com.myGirlsApp.girlsApp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    @Value("${app.url:http://localhost:8080}")
    private String appUrl;

    @Autowired
    public UserService(UserRepository userRepository, JavaMailSender mailSender) {
        this.userRepository = userRepository;
        this.mailSender = mailSender;
    }

    // Password policy: min 8 chars, 1 upper, 1 lower, 1 digit, 1 special
    public boolean isPasswordValid(String password) {
        return password != null && password.length() >= 8 &&
            password.matches(".*[A-Z].*") &&
            password.matches(".*[a-z].*") &&
            password.matches(".*\\d.*") &&
            password.matches(".*[^a-zA-Z0-9].*");
    }

    public User createUser(User user) {
        if (!isPasswordValid(user.getPassword())) {
            throw new IllegalArgumentException("Password does not meet security requirements.");
        }
        user.setEmailVerified(false);
        user.setVerificationToken(UUID.randomUUID().toString());
        User saved = userRepository.save(user);
        sendVerificationEmail(saved);
        return saved;
    }

    public void sendVerificationEmail(User user) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Verify your email");
        message.setText("Click to verify: " + appUrl + "/api/users/verify?token=" + user.getVerificationToken());
        mailSender.send(message);
    }

    public boolean verifyEmail(String token) {
        Optional<User> userOpt = userRepository.findAll().stream().filter(u -> token.equals(u.getVerificationToken())).findFirst();
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setEmailVerified(true);
            user.setVerificationToken(null);
            userRepository.save(user);
            return true;
        }
        return false;
    }

    public void requestPasswordReset(String email) {
        Optional<User> userOpt = userRepository.findAll().stream().filter(u -> email.equals(u.getEmail())).findFirst();
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setResetToken(UUID.randomUUID().toString());
            userRepository.save(user);
            sendResetEmail(user);
        }
    }

    public void sendResetEmail(User user) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Password Reset");
        message.setText("Reset your password: " + appUrl + "/api/users/reset-password?token=" + user.getResetToken());
        mailSender.send(message);
    }

    public boolean resetPassword(String token, String newPassword) {
        Optional<User> userOpt = userRepository.findAll().stream().filter(u -> token.equals(u.getResetToken())).findFirst();
        if (userOpt.isPresent() && isPasswordValid(newPassword)) {
            User user = userOpt.get();
            user.setPassword(newPassword);
            user.setResetToken(null);
            userRepository.save(user);
            return true;
        }
        return false;
    }

    public Optional<User> getUser(Long id) {
        return userRepository.findById(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User updateUser(Long id, User updatedUser) {
        return userRepository.findById(id)
                .map(user -> {
                    user.setUsername(updatedUser.getUsername());
                    user.setPassword(updatedUser.getPassword());
                    user.setRole(updatedUser.getRole());
                    return userRepository.save(user);
                })
                .orElse(null);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
