package com.nexusenroll.auth.logic;

import com.nexusenroll.auth.db.UserEntity;
import com.nexusenroll.auth.db.UserRepository;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.mindrot.jbcrypt.BCrypt;

@Singleton
public class AuthenticationManager {

    @Inject
    private UserRepository userRepository;

    public void registerUser(String username, String plainPassword, String role) throws Exception {
        if (userRepository.findByUsername(username) != null) {
            throw new Exception("User already exists");
        }

        // Hash password with BCrypt before storing in persistent DB
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        UserEntity newUser = new UserEntity(username, hashedPassword, role);

        userRepository.saveUser(newUser);
    }

    public String authenticate(String username, String plainPassword) throws Exception {
        UserEntity user = userRepository.findByUsername(username);

        if (user == null) 
        {
            throw new Exception("User not found");
        }

        // Mathematically verify BCrypt hash
        if (!BCrypt.checkpw(plainPassword, user.getPasswordHash())) {
            throw new Exception("Invalid credentials");
        }

        return JwtUtility.generateToken(user.getUsername(), user.getRole());
    }
}