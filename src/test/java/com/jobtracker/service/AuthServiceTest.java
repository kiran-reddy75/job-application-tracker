package com.jobtracker.service;

import com.jobtracker.dto.LoginRequest;
import com.jobtracker.dto.LoginResponse;
import com.jobtracker.model.AppUser;
import com.jobtracker.repository.UserRepository;
import com.jobtracker.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    UserRepository users;
    @Mock
    PasswordEncoder encoder;
    @Mock
    JwtService jwtService;

    @InjectMocks
    AuthService service;

    @Test
    void login_returnsToken_whenCredentialsAreValid() {
        AppUser user = new AppUser("kiran", "encoded-password", "USER");
        when(users.findByUsername("kiran")).thenReturn(Optional.of(user));
        when(encoder.matches("plain-password", "encoded-password")).thenReturn(true);
        when(jwtService.generateToken("kiran")).thenReturn("jwt-token");

        LoginResponse response = service.login(new LoginRequest("kiran", "plain-password"));

        assertEquals("jwt-token", response.token());
        verify(encoder).matches("plain-password", "encoded-password");
        verify(jwtService).generateToken("kiran");
    }

    @Test
    void login_throwsBadCredentials_whenUserDoesNotExist() {
        when(users.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class,
                () -> service.login(new LoginRequest("unknown", "plain-password")));

        verifyNoInteractions(encoder, jwtService);
    }

    @Test
    void login_throwsBadCredentials_whenPasswordDoesNotMatch() {
        AppUser user = new AppUser("kiran", "encoded-password", "USER");
        when(users.findByUsername("kiran")).thenReturn(Optional.of(user));
        when(encoder.matches("wrong-password", "encoded-password")).thenReturn(false);

        assertThrows(BadCredentialsException.class,
                () -> service.login(new LoginRequest("kiran", "wrong-password")));

        verify(encoder).matches("wrong-password", "encoded-password");
        verifyNoInteractions(jwtService);
    }
}