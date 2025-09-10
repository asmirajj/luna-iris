package com.myGirlsApp.girlsApp.controller;

import com.myGirlsApp.girlsApp.model.User;
import com.myGirlsApp.girlsApp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        return ResponseEntity.ok(userService.createUser(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        Optional<User> user = userService.getUser(id);
        return user.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User updatedUser) {
        User user = userService.updateUser(id, updatedUser);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/verify")
    public ResponseEntity<String> verifyEmail(@RequestParam String token) {
        boolean verified = userService.verifyEmail(token);
        return verified ? ResponseEntity.ok("Email verified!") : ResponseEntity.badRequest().body("Invalid or expired token.");
    }

    @PostMapping("/request-reset")
    public ResponseEntity<String> requestPasswordReset(@RequestParam String email) {
        userService.requestPasswordReset(email);
        return ResponseEntity.ok("If the email exists, a reset link has been sent.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestParam String token, @RequestParam String newPassword) {
        boolean reset = userService.resetPassword(token, newPassword);
        return reset ? ResponseEntity.ok("Password reset successful.") : ResponseEntity.badRequest().body("Invalid token or password policy not met.");
    }

    @GetMapping("/oauth2/success")
    public ResponseEntity<String> oauth2Success(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) {
            return ResponseEntity.status(401).body("OAuth2 authentication failed.");
        }
        String email = principal.getAttribute("email");
        String name = principal.getAttribute("name");
        // Check if user exists, else create
        Optional<User> userOpt = userService.getAllUsers().stream().filter(u -> email.equals(u.getEmail())).findFirst();
        if (userOpt.isEmpty()) {
            User user = new User();
            user.setUsername(name != null ? name : email);
            user.setEmail(email);
            user.setEmailVerified(true);
            user.setPassword(""); // No password for OAuth2 users
            user.setRole("USER");
            userService.createUser(user);
        } else {
            User user = userOpt.get();
            if (!user.isEmailVerified()) {
                user.setEmailVerified(true);
                userService.updateUser(user.getId(), user);
            }
        }
        return ResponseEntity.ok("Google sign-in successful for: " + email);
    }
}
