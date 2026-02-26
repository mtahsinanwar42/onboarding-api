package nl.tue.onboardingapi.dto.account;

import java.util.Date;
import nl.tue.onboardingapi.domain.enums.AccountType;

public record AccountResponse(
        Long id,
        Long customerId,
        String iban,
        AccountType accountType,
        Date createdAt
) {
}
