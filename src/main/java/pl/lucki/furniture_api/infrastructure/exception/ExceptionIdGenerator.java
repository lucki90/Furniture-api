package pl.lucki.furniture_api.infrastructure.exception;

import java.security.SecureRandom;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ExceptionIdGenerator {

    private static final String CHARS = "ABCDEFGHIJKLMNOPRSTUWXYZ0123456789";
    private static final String PREFIX = "FA-";
    private static final int ID_LENGTH = 8;
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String newId() {
        StringBuilder sb = new StringBuilder(PREFIX.length() + ID_LENGTH);
        sb.append(PREFIX);
        for (int i = 0; i < ID_LENGTH; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
}
