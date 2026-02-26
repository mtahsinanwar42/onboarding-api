package nl.tue.onboardingapi.dto.customer;

import java.util.Date;
import nl.tue.onboardingapi.domain.enums.OnboardingStatus;

public record CustomerResponse(
        Long id,
        Long userId,
        String firstName,
        String lastName,
        Date dateOfBirth,
        String email,
        String phone,
        String nationality,
        OnboardingStatus onboardingStatus,
        String statusUpdateNotes,
        Date statusUpdatedAt,
        Date createdAt,
        Date updatedAt
) {
}
