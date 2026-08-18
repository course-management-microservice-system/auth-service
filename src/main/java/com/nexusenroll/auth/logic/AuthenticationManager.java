package com.nexusenroll.auth.logic;

import com.nexusenroll.auth.db.UserRepository;
import com.nexusenroll.auth.db.entity.AccountStatus;
import com.nexusenroll.auth.db.entity.UserEntity;
import com.nexusenroll.auth.db.entity.UserRole;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.mindrot.jbcrypt.BCrypt;

@Singleton
public class AuthenticationManager {

    @Inject
    private UserRepository userRepository;

    public void registerUser(
            String email,
            String plainPassword,
            String firstName,
            String lastName,
            String role,
            String department,
            String advisorId) throws Exception {

        if (userRepository.findByEmail(email) != null) {
            throw new Exception("User already exists");
        }

        // Hash password with BCrypt before storing in persistent DB
        String hashedPassword = BCrypt.hashpw(
                plainPassword,
                BCrypt.gensalt());

        UserEntity newUser = new UserEntity(
                email,
                hashedPassword,
                firstName,
                lastName,
                UserRole.valueOf(role),
                AccountStatus.ACTIVE,
                department,
                advisorId);

        userRepository.saveUser(newUser);
    }

    public String authenticate(String email, String plainPassword) throws Exception {
        UserEntity user = userRepository.findByEmail(email);

        if (user == null) {
            throw new Exception("User not found");
        }

        // Mathematically verify BCrypt hash
        if (!BCrypt.checkpw(plainPassword, user.getPasswordHash())) {
            throw new Exception("Invalid credentials");
        }

        return JwtUtility.generateToken(user.getUserId(), user.getRole().toString());
    }

}