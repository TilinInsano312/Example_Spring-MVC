package com.example.supermarket.shared;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {
    public Integer requireId(Jwt jwt) {
        if (jwt != null) {
            Object claim = jwt.getClaim("userId");
            if (claim instanceof Number id && id.longValue() > 0 && id.longValue() <= Integer.MAX_VALUE) {
                return id.intValue();
            }
        }
        throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Token sin identificador de usuario");
    }
}
