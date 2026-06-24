package com.dbbrowser.service;



import com.dbbrowser.security.CustomUserDetails;
import com.dbbrowser.security.JwtTokenProvider;
import com.dbbrowser.dto.request.LoginRequest;
import com.dbbrowser.dto.response.LoginResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    public AuthService(AuthenticationManager authenticationManager, JwtTokenProvider tokenProvider) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    public LoginResponse login(LoginRequest request) {
        try {
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword());
            Authentication auth = authenticationManager.authenticate(authToken);

            String token = tokenProvider.generateToken((org.springframework.security.core.userdetails.UserDetails) auth.getPrincipal());
            long expiresIn = tokenProvider.getJwtExpirationMs();

            return new LoginResponse(token, request.getUsername(), expiresIn);
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Invalid username or password");
        }
    }
}
