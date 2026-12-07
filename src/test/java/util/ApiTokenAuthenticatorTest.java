package util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiTokenAuthenticatorTest {

    private static final String TOKEN = "A".repeat(32);

    @Test
    void authorizesMatchingBearerToken() {
        ApiTokenAuthenticator authenticator = new ApiTokenAuthenticator(TOKEN);

        assertTrue(authenticator.isAuthorized("Bearer " + TOKEN));
        assertTrue(authenticator.isAuthorized("bearer " + TOKEN));
    }

    @Test
    void rejectsMissingMalformedAndIncorrectAuthorizationHeaders() {
        ApiTokenAuthenticator authenticator = new ApiTokenAuthenticator(TOKEN);

        assertFalse(authenticator.isAuthorized(null));
        assertFalse(authenticator.isAuthorized(TOKEN));
        assertFalse(authenticator.isAuthorized("Basic " + TOKEN));
        assertFalse(authenticator.isAuthorized("Bearer  " + TOKEN));
        assertFalse(authenticator.isAuthorized("Bearer " + "B".repeat(32)));
        assertFalse(authenticator.isAuthorized("Bearer " + TOKEN + " "));
    }

    @Test
    void requiresConfiguredStrongTokenWithoutWhitespace() {
        assertThrows(IllegalStateException.class, () -> new ApiTokenAuthenticator(null));
        assertThrows(IllegalStateException.class, () -> new ApiTokenAuthenticator("  "));
        assertThrows(IllegalStateException.class, () -> new ApiTokenAuthenticator("short"));
        assertThrows(IllegalStateException.class, () -> new ApiTokenAuthenticator("A".repeat(31)));
        assertThrows(IllegalStateException.class, () -> new ApiTokenAuthenticator("A".repeat(31) + " "));
    }

    @Test
    void countsUtf8BytesWhenEnforcingMinimumTokenLength() {
        String token = "é".repeat(16);
        ApiTokenAuthenticator authenticator = new ApiTokenAuthenticator(token);

        assertTrue(authenticator.isAuthorized("Bearer " + token));
        assertThrows(IllegalStateException.class, () -> new ApiTokenAuthenticator("é".repeat(15)));
    }
}