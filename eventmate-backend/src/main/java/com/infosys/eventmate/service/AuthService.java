package com.infosys.eventmate.service;

//Handles registration logic
//Handles login logic
//Contains all the rules



import com.infosys.eventmate.dto.AuthResponse;
import com.infosys.eventmate.dto.LoginRequest;
import com.infosys.eventmate.dto.RegisterRequest;
import com.infosys.eventmate.entity.User;
import com.infosys.eventmate.repository.UserRepository;
import com.infosys.eventmate.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    // Register new user
    public AuthResponse register(RegisterRequest request) {

        // Check if passwords match
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return new AuthResponse(null, null, null, null, "Passwords do not match");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            return new AuthResponse(null, null, null, null, "Email already exists");
        }

        // Validate role
        if (!request.getRole().equalsIgnoreCase("USER") && !request.getRole().equalsIgnoreCase("ADMIN")) {
            return new AuthResponse(null, null, null, null, "Invalid role. Must be USER or ADMIN");
        }

        // Create new user
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        //password encoder
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(request.getRole().toUpperCase());

        // Save user
        userRepository.save(user);

        return new AuthResponse(null, user.getName(), user.getEmail(), user.getRole(), "Registration successful");
    }

    // Login user
    public AuthResponse login(LoginRequest request) {

        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);

        if (user == null) {
            return new AuthResponse(null, null, null, null, "Invalid email or password");
        }

        // Check password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return new AuthResponse(null, null, null, null, "Invalid email or password");
        }

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());

        return new AuthResponse(token, user.getName(), user.getEmail(), user.getRole(), "Login successful");
    }
}