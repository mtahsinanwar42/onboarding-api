package nl.tue.onboardingapi.util;

import java.util.Locale;

public final class StringUtils {

    private StringUtils() {
    }

    public static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
