package com.gik.settingsstorage.support;

import com.gik.settingsstorage.entity.Account;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityTestUtils {

    private SecurityTestUtils() {
    }

    public static void authenticate(Account account) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(account, null, account.getAuthorities())
        );
    }

    public static void clear() {
        SecurityContextHolder.clearContext();
    }
}
