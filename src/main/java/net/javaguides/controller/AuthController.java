package net.javaguides.controller;

import net.javaguides.dto.AuthResponse;
import net.javaguides.dto.LoginDto;
import net.javaguides.dto.RegisterDto;
import net.javaguides.entity.User;
import net.javaguides.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterDto registerDto) {
        if (userRepository.findByEmail(registerDto.getEmail()).isPresent()) {
            return new ResponseEntity<>("Email already exists", HttpStatus.BAD_REQUEST);
        }

        User user = new User();
        user.setName(registerDto.getName());
        user.setEmail(registerDto.getEmail());
        user.setPassword(registerDto.getPassword()); // In production, use BCrypt!

        userRepository.save(user);
        return new ResponseEntity<>("User registered successfully", HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginDto loginDto) {
        Optional<User> userOptional = userRepository.findByEmail(loginDto.getEmail());

        if (userOptional.isPresent() && userOptional.get().getPassword().equals(loginDto.getPassword())) {
            User user = userOptional.get();
            
            // Generate a dummy token for now
            String token = UUID.randomUUID().toString();
            
            AuthResponse.UserResponse userResponse = new AuthResponse.UserResponse(user.getName(), user.getEmail());
            AuthResponse authResponse = new AuthResponse(token, userResponse);
            
            return new ResponseEntity<>(authResponse, HttpStatus.OK);
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
