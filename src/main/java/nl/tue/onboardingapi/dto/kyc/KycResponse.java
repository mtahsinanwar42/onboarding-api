package nl.tue.onboardingapi.dto.kyc;

import java.util.Date;
import nl.tue.onboardingapi.domain.enums.DocumentType;

public record KycResponse(
        Long id,
        Long customerId,
        DocumentType documentType,
        String documentNo,
        String issuingCountry,
        Date expiryDate,
        Date submittedAt
) {
}
