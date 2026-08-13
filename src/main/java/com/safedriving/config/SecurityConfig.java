package com.safedriving.config;

import com.safedriving.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Phân quyền cơ bản theo 3 role: ADMIN, MANAGER, DRIVER - giữ tương tự bản gốc.
 * Vì chưa có giao thức MQTT/WebSocket nên không cần các rule public cho
 * "/ws/**".
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthenticationFilter;
        private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                return http
                                .csrf(csrf -> csrf.disable())
                                .cors(cors -> {
                                })
                                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))
                                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                                .requestMatchers(
                                                                "/auth/**",
                                                                "/v3/api-docs/**",
                                                                "/swagger-ui/**",
                                                                "/swagger-ui.html",
                                                                "/api-docs/**",
                                                                "/actuator/**")
                                                .permitAll()
                                                .requestMatchers("/ws/**").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/firmware/latest").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/health").permitAll()

                                                // ADMIN only
                                                .requestMatchers("/accounts/**").hasRole("ADMIN")
                                                .requestMatchers("/firmware/**").hasRole("ADMIN")

                                                // ADMIN + MANAGER
                                                .requestMatchers(HttpMethod.POST, "/vehicles/**", "/routes/**",
                                                                "/trips/**",
                                                                "/drivers/**", "/assignments/**")
                                                .hasAnyRole("ADMIN", "MANAGER")
                                                .requestMatchers(HttpMethod.PUT, "/vehicles/**", "/routes/**",
                                                                "/trips/**",
                                                                "/drivers/**", "/assignments/**")
                                                .hasAnyRole("ADMIN", "MANAGER")
                                                .requestMatchers(HttpMethod.PATCH, "/vehicles/**", "/routes/**",
                                                                "/trips/**",
                                                                "/drivers/**", "/assignments/**")
                                                .hasAnyRole("ADMIN", "MANAGER")
                                                .requestMatchers(HttpMethod.DELETE, "/vehicles/**", "/routes/**",
                                                                "/trips/**",
                                                                "/drivers/**", "/assignments/**")
                                                .hasAnyRole("ADMIN", "MANAGER")
                                                .requestMatchers("/devices/**").hasAnyRole("ADMIN", "MANAGER")
                                                .requestMatchers(HttpMethod.GET, "/statistics/**")
                                                .hasAnyRole("ADMIN", "MANAGER")

                                                // ADMIN + MANAGER + DRIVER (đọc dữ liệu)
                                                .requestMatchers(HttpMethod.GET, "/vehicles/**", "/routes/**",
                                                                "/trips/**",
                                                                "/drivers/**", "/assignments/**")
                                                .hasAnyRole("ADMIN", "MANAGER", "DRIVER")

                                                .anyRequest().authenticated())
                                .build();
        }

        @Bean
        PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
                return config.getAuthenticationManager();
        }

        @Bean
        CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration configuration = new CorsConfiguration();
                configuration.setAllowedOriginPatterns(Arrays.asList("*"));
                configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
                configuration.setAllowedHeaders(Arrays.asList("*"));
                configuration.setExposedHeaders(Arrays.asList("Authorization"));
                configuration.setAllowCredentials(true);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration);
                return source;
        }
}
