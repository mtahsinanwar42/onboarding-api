package nl.tue.onboardingapi.dto.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import nl.tue.onboardingapi.domain.enums.OnboardingStatus;

public record UpdateStatusRequest(
        @NotNull OnboardingStatus status,
        @NotBlank String reason
) {
}
