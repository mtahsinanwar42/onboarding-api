package nl.tue.onboardingapi.dto.auth;

import java.util.List;
import nl.tue.onboardingapi.domain.enums.Role;

public record AuthResponse(
        String token,
        String email,
        List<Role> roles
) {
}
