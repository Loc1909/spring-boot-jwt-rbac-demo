package com.example.demo.service;

import com.example.demo.dto.AuthRequest;
import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.ChangePasswordRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.RegisterResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.InvalidCredentialsException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepo;
    private final JwtService jwt;

    public AuthService(UserRepository userRepo, JwtService jwt) {
        this.userRepo = userRepo;
        this.jwt = jwt;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest req) {
        if (userRepo.existsByUsername(req.username()))
            throw new NotFoundException("Username already exists");

        User u = new User();
        u.setUsername(req.username());
        u.setPasswordHash(BCrypt.hashpw(req.password(), BCrypt.gensalt()));
        u.setRole(req.role() == null ? Role.USER : req.role());
        User savedUser = userRepo.save(u);

        return new RegisterResponse(savedUser.getUsername(), savedUser.getRole().toString());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(AuthRequest req) {
        var u = userRepo.findByUsername(req.username())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials"));

        if (!BCrypt.checkpw(req.password(), u.getPasswordHash()))
            throw new InvalidCredentialsException("Invalid credentials");

        return new AuthResponse(jwt.generateToken(u));
    }

    @Transactional
    public void changePassword(ChangePasswordRequest req) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));

        // Validate old password
        if (!BCrypt.checkpw(req.oldPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }

        // Validate new password and confirm password match
        if (!req.newPassword().equals(req.confirmNewPassword())) {
            throw new BadRequestException("New password confirmation does not match");
        }

        // Validate new password is different from old password
        if (BCrypt.checkpw(req.newPassword(), user.getPasswordHash())) {
            throw new BadRequestException("New password must be different from the current password");
        }

        // Update password
        user.setPasswordHash(BCrypt.hashpw(req.newPassword(), BCrypt.gensalt()));
        userRepo.save(user);
    }
}
