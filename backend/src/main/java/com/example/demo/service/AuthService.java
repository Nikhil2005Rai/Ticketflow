package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.exception.ApiException;
import com.example.demo.repository.UserRepository;
import com.example.demo.dto.auth.AuthUser;
import com.example.demo.dto.auth.LoginRequest;
import com.example.demo.dto.auth.RegisterRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
    }

    @Transactional
    public AuthUser register(RegisterRequest request){
        User user = new User(request.name(),request.email().toLowerCase(),passwordEncoder.encode(request.password()));
        return AuthUser.from(userRepository.saveAndFlush(user));
    }

    public AuthUser login(LoginRequest request){
        User user = userRepository.findByEmail(request.email().toLowerCase())
                .filter(u -> passwordEncoder.matches(request.password(),u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED,"INVALID_CREDENTIALS","Incorrect email or password."));
        return AuthUser.from(user);
    }
}
