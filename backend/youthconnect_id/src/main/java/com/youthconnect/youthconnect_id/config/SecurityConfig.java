package com.youthconnect.youthconnect_id.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.youthconnect.youthconnect_id.security.JwtAuthenticationFilter;

import jakarta.servlet.DispatcherType;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            // 401 tells the website to go back to the login page. 403 means the account may not do this
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(auth -> auth
                // Error replies, so a failed request keeps its own status
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                // Public endpoints - No authentication required
                .requestMatchers("/api/auth/login").permitAll()
                .requestMatchers("/api/auth/register").permitAll()
                .requestMatchers("/api/admin/auth/**").permitAll()
                .requestMatchers("/api/password-reset/**").permitAll()
                
                // Admin endpoints
                .requestMatchers("/api/admin/users/**").hasAnyRole("ADMIN", "SK_OFFICIAL")
                .requestMatchers("/api/admin/concerns/**").hasAnyRole("ADMIN", "SK_OFFICIAL")
                // The SK Official portal reads these lists and manages youth profiles
                .requestMatchers(HttpMethod.GET,
                    "/api/administrator/users", "/api/administrator/users/*",
                    "/api/administrator/youth-profiles", "/api/administrator/youth-profiles/*",
                    "/api/administrator/sk-officials", "/api/administrator/sk-officials/*"
                ).hasAnyRole("ADMIN", "SK_OFFICIAL")
                .requestMatchers(HttpMethod.PUT,
                    "/api/administrator/users/*", "/api/administrator/users/*/reactivate",
                    "/api/administrator/youth-profiles/*", "/api/administrator/youth-profiles/*/deactivate"
                ).hasAnyRole("ADMIN", "SK_OFFICIAL")
                .requestMatchers("/api/administrator/**").hasRole("ADMIN")
                
                // SK Official endpoints
                // Youths see the same list of events
                .requestMatchers(HttpMethod.GET, "/api/sk/events").authenticated()
                .requestMatchers("/api/sk/**").hasAnyRole("SK_OFFICIAL", "ADMIN")
                
                // Protected endpoints. The controllers also check that the data belongs to the caller
                .requestMatchers("/api/concerns/**").authenticated()
                .requestMatchers("/api/events/**").authenticated()
                .requestMatchers("/api/notifications/**").authenticated()
                
                // All other requests
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Allow all your origins including production
        configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:4200",
            "http://localhost:3000",
            "http://localhost:8080",
            "http://127.0.0.1:4200",
            "http://127.0.0.1:8080",
            "https://sk183pasay.site"  // ✅ ADD YOUR PRODUCTION DOMAIN
        ));
        
        configuration.setAllowedMethods(Arrays.asList(
            "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"
        ));
        
        configuration.setAllowedHeaders(Arrays.asList(
            "Authorization",
            "Content-Type",
            "X-Requested-With",
            "Accept",
            "Origin",
            "Access-Control-Request-Method",
            "Access-Control-Request-Headers"
        ));
        
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        configuration.setExposedHeaders(Arrays.asList(
            "Authorization",
            "Content-Disposition"
        ));
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
}