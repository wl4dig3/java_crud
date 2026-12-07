package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class ApiTokenAuthenticator {

    private static final int MINIMUM_TOKEN_BYTES = 32;
    private final byte[] expectedToken;

    public ApiTokenAuthenticator(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("API_TOKEN environment variable must be configured.");
        }

        byte[] tokenBytes = token.getBytes(StandardCharsets.UTF_8);
        if (tokenBytes.length < MINIMUM_TOKEN_BYTES || token.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalStateException("API_TOKEN must contain at least 32 non-whitespace UTF-8 bytes.");
        }
        expectedToken = tokenBytes;
    }

    public static ApiTokenAuthenticator fromEnvironment() {
        return new ApiTokenAuthenticator(System.getenv("API_TOKEN"));
    }

    public boolean isAuthorized(String authorizationHeader) {
        if (authorizationHeader == null
                || !authorizationHeader.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return false;
        }

        byte[] suppliedToken = authorizationHeader.substring(7).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expectedToken, suppliedToken);
    }
}