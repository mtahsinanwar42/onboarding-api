package nl.tue.onboardingapi.util;

import java.util.Random;

public final class IbanUtils {

    private static final Random RANDOM = new Random();

    private IbanUtils() {
    }

    public static String generateDummyIban() {
        StringBuilder builder = new StringBuilder("NL");
        builder.append(String.format("%02d", RANDOM.nextInt(99)));
        builder.append("BANK");
        for (int i = 0; i < 10; i++) {
            builder.append(RANDOM.nextInt(10));
        }
        return builder.toString();
    }
}
