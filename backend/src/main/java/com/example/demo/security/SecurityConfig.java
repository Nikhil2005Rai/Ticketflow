package com.example.demo.security;

import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, SessionCookie session, UserRepository userRepository,
                                    @Qualifier("handlerExceptionResolver") HandlerExceptionResolver errors) throws Exception {
        var jwtFilter = new JwtAuthenticationFilter(session,userRepository,errors);

        http.csrf(csrf->csrf.disable())
                .logout(l->l.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((request,response,ex) -> errors.resolveException(request,response,null,ex))
                        .accessDeniedHandler((request,response,ex) -> errors.resolveException(request,response,null,ex)))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(HttpMethod.GET,"/api/health").permitAll()
                        .requestMatchers(HttpMethod.POST,"/api/auth/register","/api/auth/login","/api/auth/logout").permitAll()
                        .requestMatchers(HttpMethod.GET,"/swagger-ui/**","/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.GET,"/v3/api-docs/**").permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFilter,UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
}
