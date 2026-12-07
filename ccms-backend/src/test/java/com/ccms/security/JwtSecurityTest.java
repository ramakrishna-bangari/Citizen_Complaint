package com.ccms.security;

import com.ccms.entity.Role;
import com.ccms.entity.User;
import com.ccms.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtSecurityTest {

    private JwtService jwtService;
    private JwtProperties jwtProperties;

    @Mock
    private UserRepository userRepository;
    @Mock
    private FilterChain filterChain;

    private User citizen;

    @BeforeEach
    void setUp() {
        jwtProperties = new JwtProperties();
        jwtProperties.setSecret(Base64.getEncoder().encodeToString("test-secret-key-for-citizen-complaint-system-256bit".getBytes()));
        jwtProperties.setAccessTokenExpiration(900000L);
        jwtProperties.setRefreshTokenExpiration(604800000L);
        jwtService = new JwtService(jwtProperties);

        Role citizenRole = Role.builder().id(1L).roleName("CITIZEN").build();
        citizen = User.builder().id(42L).firstName("Ravi").lastName("K").email("ravi@example.com").phone("9876543210").role(citizenRole).isActive(true).build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void generateAndValidateToken_succeedsForMatchingUser() {
        String token = jwtService.generateAccessToken(citizen);

        assertEquals(42L, jwtService.extractUserId(token));
        assertTrue(jwtService.isTokenValid(token, citizen));
    }

    @Test
    void isTokenValid_rejectsExpiredOrTamperedToken() {
        jwtProperties.setAccessTokenExpiration(-1000L);
        String expiredToken = jwtService.generateAccessToken(citizen);

        assertNull(jwtService.extractUserId(expiredToken));
        assertFalse(jwtService.isTokenValid(expiredToken, citizen));
        assertFalse(jwtService.isTokenValid("tampered.jwt.token", citizen));
    }

    @Test
    void jwtFilter_authenticatesFromHttpOnlyCookieAndSkipsInactiveUser() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userRepository);
        String token = jwtService.generateAccessToken(citizen);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("accessToken", token));
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(userRepository.findById(42L)).thenReturn(Optional.of(citizen));

        filter.doFilterInternal(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(citizen, SecurityContextHolder.getContext().getAuthentication().getPrincipal());
        verify(filterChain, times(1)).doFilter(request, response);

        SecurityContextHolder.clearContext();
        citizen.setIsActive(false);
        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
