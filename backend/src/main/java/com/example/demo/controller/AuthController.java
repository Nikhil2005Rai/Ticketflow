package com.example.demo.controller;

import com.example.demo.security.SessionCookie;
import com.example.demo.service.AuthService;
import com.example.demo.dto.auth.AuthUser;
import com.example.demo.dto.auth.LoginRequest;
import com.example.demo.dto.auth.RegisterRequest;
import com.nimbusds.jose.JOSEException;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final SessionCookie session;

    public AuthController(AuthService authService, SessionCookie session){
        this.authService=authService;
        this.session=session;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthUser> register(@Valid @RequestBody RegisterRequest request) throws JOSEException {
        return signedIn(authService.register(request),HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthUser> login(@Valid @RequestBody LoginRequest request) throws JOSEException {
        return signedIn(authService.login(request),HttpStatus.OK);
    }

    @GetMapping("/me")
    public AuthUser me(@AuthenticationPrincipal AuthUser user){
        return user;
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(){
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE,session.clear().toString()).build();
    }

    private ResponseEntity<AuthUser> signedIn(AuthUser user,HttpStatus status) throws JOSEException {
        String cookie = session.issue(user.id()).toString();
        return ResponseEntity.status(status).header(HttpHeaders.SET_COOKIE,cookie).body(user);
    }
}
