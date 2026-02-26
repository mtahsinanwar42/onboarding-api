package nl.tue.onboardingapi.dto.customer;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import java.util.Date;

public record CreateOnboardingRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotNull @Past @JsonFormat(pattern = "yyyy-MM-dd") Date dateOfBirth,
        @NotBlank String phone,
        @NotBlank String nationality
) {
}
