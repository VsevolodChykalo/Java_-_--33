package com.example.ordermanagement.config;

import com.example.ordermanagement.entity.User;
import com.example.ordermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    public PasswordEncoder passwordEncoder() {
        logger.info("Initializing BCrypt password encoder");
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        logger.info("Configuring security filter chain...");

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/dashboard", "/products", "/orders", "/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/swagger-resources/**", "/webjars/**", "/api/auth/**", "/api/test/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(simpleTokenFilter(), UsernamePasswordAuthenticationFilter.class);

        logger.info("Security filter chain configured successfully");
        return http.build();
    }

    @Bean
    public SimpleTokenFilter simpleTokenFilter() {
        return new SimpleTokenFilter();
    }

    public static class SimpleTokenFilter extends OncePerRequestFilter {
        private static final Logger logger = LoggerFactory.getLogger(SimpleTokenFilter.class);

        @Autowired
        private UserRepository userRepository;

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                throws ServletException, IOException {
            
            String authHeader = request.getHeader("Authorization");
            
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                logger.debug("Processing token: {}", token);
                
                // Перевіряємо, чи це наш простий токен
                if (token.startsWith("simple-token-")) {
                    try {
                        String userIdStr = token.substring(13); // "simple-token-".length()
                        Long userId = Long.parseLong(userIdStr);
                        
                        // Отримуємо користувача з бази даних
                        User user = userRepository.findById(userId).orElse(null);
                        
                        if (user != null && user.getActive()) {
                            // Створюємо простий аутентифікований користувач
                            SimpleUserDetails userDetails = new SimpleUserDetails(
                                user.getUserId(), 
                                user.getEmail(), 
                                user.getRole()
                            );
                            
                            // Встановлюємо аутентифікацію в контекст
                            SimpleAuthenticationToken authentication = new SimpleAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities()
                            );
                            org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(authentication);
                            
                            logger.debug("User authenticated with simple token, userId: {}, role: {}", userId, user.getRole());
                        } else {
                            logger.warn("User not found or inactive, userId: {}", userId);
                        }
                    } catch (NumberFormatException e) {
                        logger.warn("Invalid simple token format: {}", token);
                    }
                }
            }
            
            filterChain.doFilter(request, response);
        }
    }

    // Прості класи для аутентифікації
    public static class SimpleUserDetails implements org.springframework.security.core.userdetails.UserDetails {
        private final Long userId;
        private final String email;
        private final String role;

        public SimpleUserDetails(Long userId, String email, String role) {
            this.userId = userId;
            this.email = email;
            this.role = role;
        }

        public Long getUserId() { return userId; }
        public String getEmail() { return email; }
        public String getRole() { return role; }

        @Override
        public java.util.Collection<? extends org.springframework.security.core.GrantedAuthority> getAuthorities() {
            return java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority(role));
        }

        @Override
        public String getPassword() { return null; }

        @Override
        public String getUsername() { return email; }

        @Override
        public boolean isAccountNonExpired() { return true; }

        @Override
        public boolean isAccountNonLocked() { return true; }

        @Override
        public boolean isCredentialsNonExpired() { return true; }

        @Override
        public boolean isEnabled() { return true; }
    }

    public static class SimpleAuthenticationToken extends org.springframework.security.authentication.AbstractAuthenticationToken {
        private final SimpleUserDetails userDetails;

        public SimpleAuthenticationToken(SimpleUserDetails userDetails, Object credentials, 
                                       java.util.Collection<? extends org.springframework.security.core.GrantedAuthority> authorities) {
            super(authorities);
            this.userDetails = userDetails;
            setAuthenticated(true);
        }

        @Override
        public Object getCredentials() { return null; }

        @Override
        public Object getPrincipal() { return userDetails; }
    }
}
