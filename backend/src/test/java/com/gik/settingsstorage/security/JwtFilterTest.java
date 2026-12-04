package com.gik.settingsstorage.security;

import com.gik.settingsstorage.entity.Account;
import com.gik.settingsstorage.enums.UserRole;
import com.gik.settingsstorage.service.account.AccountService;
import com.gik.settingsstorage.support.SecurityTestUtils;
import com.gik.settingsstorage.support.TestDataFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtFilterTest {

    @Mock
    private JwtProvider jwtProvider;

    @Mock
    private AccountService accountService;

    private JwtFilter filter;

    @BeforeEach
    void setUp() {
        filter = new JwtFilter(jwtProvider, accountService);
        SecurityTestUtils.clear();
    }

    @AfterEach
    void tearDown() {
        SecurityTestUtils.clear();
    }

    private MockFilterChain doFilter(MockHttpServletRequest request) throws Exception {
        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(request, new MockHttpServletResponse(), chain);
        return chain;
    }

    @Test
    void continuesWithoutAuthorizationHeader() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();

        MockFilterChain chain = doFilter(request);

        assertSame(request, chain.getRequest());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtProvider);
    }

    @Test
    void ignoresNonBearerHeader() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic dXNlcjpwYXNz");

        MockFilterChain chain = doFilter(request);

        assertSame(request, chain.getRequest());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtProvider);
    }

    @Test
    void authenticatesWithValidToken() throws Exception {
        Account account = TestDataFactory.account(1, "john", UserRole.USER);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");

        when(jwtProvider.validateToken("valid-token")).thenReturn(true);
        when(jwtProvider.getLoginFromToken("valid-token")).thenReturn("john");
        when(accountService.findByLogin("john")).thenReturn(account);

        MockFilterChain chain = doFilter(request);

        assertSame(request, chain.getRequest());
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(authentication);
        assertSame(account, authentication.getPrincipal());
        assertTrue(authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_USER")));
    }

    @Test
    void skipsAuthenticationForInvalidToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid-token");

        when(jwtProvider.validateToken("invalid-token")).thenReturn(false);

        MockFilterChain chain = doFilter(request);

        assertSame(request, chain.getRequest());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(jwtProvider).validateToken("invalid-token");
    }

    @Test
    void continuesWhenAccountCannotBeLoaded() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");

        when(jwtProvider.validateToken("valid-token")).thenReturn(true);
        when(jwtProvider.getLoginFromToken("valid-token")).thenReturn("deleted");
        when(accountService.findByLogin("deleted")).thenThrow(new UsernameNotFoundException("Login not found"));

        MockFilterChain chain = doFilter(request);

        assertSame(request, chain.getRequest());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
