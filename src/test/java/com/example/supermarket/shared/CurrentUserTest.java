package com.example.supermarket.shared;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CurrentUserTest {
    private final CurrentUser currentUser = new CurrentUser();

    @Test
    void returnsIdFromTokenClaim() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getClaim("userId")).thenReturn(42);

        assertThat(currentUser.requireId(jwt)).isEqualTo(42);
    }

    @Test
    void rejectsMissingToken() {
        assertThatThrownBy(() -> currentUser.requireId(null))
            .isInstanceOf(ApiException.class)
            .extracting("status", "code")
            .containsExactly(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
    }

    @Test
    void rejectsTokenWithoutId() {
        Jwt jwt = mock(Jwt.class);

        assertThatThrownBy(() -> currentUser.requireId(jwt))
            .isInstanceOf(ApiException.class)
            .extracting("status", "code")
            .containsExactly(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
    }

    @Test
    void rejectsInvalidId() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getClaim("userId")).thenReturn(0);

        assertThatThrownBy(() -> currentUser.requireId(jwt))
            .isInstanceOf(ApiException.class)
            .extracting("status", "code")
            .containsExactly(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
    }
}
