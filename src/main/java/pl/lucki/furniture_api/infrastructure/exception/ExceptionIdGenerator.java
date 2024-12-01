package pl.lucki.furniture_api.infrastructure.exception;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.security.SecureRandom;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ExceptionIdGenerator {

    private static final String[] CHARS = "ABCDEFGHIJKLMNOPRSTUWXYZ0123456789".split("");
    private static final String PREFIX = "FA-";

    public static String newId() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(PREFIX);
        SecureRandom random = new SecureRandom();
        for (int i = 0; i < 8; i++) {
            stringBuilder.append(CHARS[random.nextInt(CHARS.length)]);
        }
        return stringBuilder.toString();
    }
}
