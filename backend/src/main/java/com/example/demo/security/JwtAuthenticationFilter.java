package com.example.demo.security;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.dto.auth.AuthUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.util.WebUtils;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final SessionCookie session;
    private final UserRepository userRepository;
    private final HandlerExceptionResolver errors;

    public JwtAuthenticationFilter(SessionCookie session,UserRepository userRepository,HandlerExceptionResolver errors){
        this.session=session;
        this.userRepository=userRepository;
        this.errors=errors;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try{
            authenticate(request);
        }catch(RuntimeException ex){
            errors.resolveException(request,response,null,ex);
            return;
        }
        filterChain.doFilter(request,response);
    }

    private void authenticate(HttpServletRequest request){
        Cookie cookie = WebUtils.getCookie(request,SessionCookie.NAME);
        if(cookie==null) return;

        Long userId = session.readUserId(cookie.getValue());
        if(userId==null) return;

        User user = userRepository.findById(userId).orElse(null);
        if(user==null) return;

        var auth = UsernamePasswordAuthenticationToken.authenticated(AuthUser.from(user),null,List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
