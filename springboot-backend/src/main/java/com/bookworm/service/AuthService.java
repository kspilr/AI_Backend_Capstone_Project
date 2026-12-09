package com.bookworm.service;

import com.bookworm.config.JwtService;
import com.bookworm.dto.AuthDTO;
import com.bookworm.entity.Role;
import com.bookworm.entity.User;
import com.bookworm.exception.BadRequestException;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.exception.UnauthorizedException;
import com.bookworm.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthDTO.AuthResponse register(AuthDTO.RegisterRequest request) {
        if (userRepository.existsByEmail(request.email().toLowerCase().trim())) {
            raiseDuplicateEmail();
        }

        User user = new User(
                request.name().trim(),
                request.email().toLowerCase().trim(),
                passwordEncoder.encode(request.password()),
                Role.REGISTERED
        );
        user = userRepository.save(user);

        String token = jwtService.generateToken(user.getEmail(), user.getId(), user.getRole().name());
        return new AuthDTO.AuthResponse(token, "Bearer", user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getGiftPoints());
    }

    private void raiseDuplicateEmail() {
        throw new BadRequestException("Email is already registered");
    }

    public AuthDTO.AuthResponse login(AuthDTO.LoginRequest request) {
        User user = userRepository.findByEmail(request.email().toLowerCase().trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail(), user.getId(), user.getRole().name());
        return new AuthDTO.AuthResponse(token, "Bearer", user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getGiftPoints());
    }

    @Transactional
    public AuthDTO.AuthResponse createGuestSession() {
        String guestId = UUID.randomUUID().toString().substring(0, 8);
        String guestEmail = "guest_" + guestId + "@bookworm.guest";
        User guest = new User("Guest User (" + guestId + ")", guestEmail, passwordEncoder.encode(UUID.randomUUID().toString()), Role.GUEST);
        guest.setGiftPoints(0);
        guest = userRepository.save(guest);

        String token = jwtService.generateToken(guest.getEmail(), guest.getId(), guest.getRole().name());
        return new AuthDTO.AuthResponse(token, "Bearer", guest.getId(), guest.getName(), guest.getEmail(), guest.getRole(), guest.getGiftPoints());
    }

    public AuthDTO.UserProfileResponse getCurrentUserProfile(User user) {
        if (user == null) {
            throw new UnauthorizedException("User is not authenticated");
        }
        return new AuthDTO.UserProfileResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getGiftPoints());
    }
}
