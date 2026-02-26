package nl.tue.onboardingapi.dto.error;

import java.util.Date;

public record ErrorResponse(
        String code,
        String message,
        String path,
        Date timestamp
) {
}
