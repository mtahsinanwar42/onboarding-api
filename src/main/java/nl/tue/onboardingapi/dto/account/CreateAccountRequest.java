package nl.tue.onboardingapi.dto.account;

import jakarta.validation.constraints.NotNull;
import nl.tue.onboardingapi.domain.enums.AccountType;

public record CreateAccountRequest(
        @NotNull AccountType accountType
) {
}
