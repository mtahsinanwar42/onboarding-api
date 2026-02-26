package nl.tue.onboardingapi.service;

import java.util.ArrayList;
import java.util.List;
import nl.tue.onboardingapi.domain.entity.User;
import nl.tue.onboardingapi.domain.enums.Role;
import nl.tue.onboardingapi.dto.auth.AuthResponse;
import nl.tue.onboardingapi.dto.auth.LoginRequest;
import nl.tue.onboardingapi.dto.auth.RegisterRequest;
import nl.tue.onboardingapi.exception.ConflictException;
import nl.tue.onboardingapi.exception.ForbiddenException;
import nl.tue.onboardingapi.exception.UnauthorizedException;
import nl.tue.onboardingapi.repository.UserRepository;
import nl.tue.onboardingapi.security.JwtTokenProvider;
import nl.tue.onboardingapi.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    public AuthResponse register(RegisterRequest request) {
        String email = StringUtils.normalizeEmail(request.email());

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email already exists");
        }

        List<Role> requestedRoles = request.roles();
        List<Role> roles = new ArrayList<>();
        if (requestedRoles == null || requestedRoles.isEmpty()) {
            roles.add(Role.CUSTOMER);
        } else {
            if (!currentUserIsAdmin()) {
                throw new ForbiddenException("Only ADMIN can assign roles during registration");
            }
            roles.addAll(requestedRoles);
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRoles(roles.stream().distinct().toList());
        user.setEnabled(true);

        User saved = userRepository.save(user);

        String token = jwtTokenProvider.generateToken(saved.getEmail(), saved.getRoles());
        return new AuthResponse(token, saved.getEmail(), saved.getRoles());
    }

    public AuthResponse login(LoginRequest request) {
        String email = StringUtils.normalizeEmail(request.email());
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        } catch (BadCredentialsException ex) {
            throw new UnauthorizedException("Invalid email or password");
        }

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!user.isEnabled()) {
            throw new UnauthorizedException("User account is disabled");
        }

        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRoles());
        return new AuthResponse(token, user.getEmail(), user.getRoles());
    }

    private boolean currentUserIsAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
