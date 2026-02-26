package nl.tue.onboardingapi.dto.kyc;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;
import nl.tue.onboardingapi.domain.enums.DocumentType;

public record SubmitKycRequest(
        @NotNull DocumentType documentType,
        @NotBlank String documentNo,
        @NotBlank String issuingCountry,
        @NotNull @Future @JsonFormat(pattern = "yyyy-MM-dd") Date expiryDate
) {
}
