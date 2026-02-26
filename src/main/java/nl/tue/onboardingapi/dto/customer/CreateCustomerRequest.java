package nl.tue.onboardingapi.dto.customer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCustomerRequest(
        @NotBlank @Email String userEmail,
        @NotNull @Valid CreateOnboardingRequest customer
) {
}
