package com.yugo.token.config;

import com.yugo.token.security.InternalApiFilter;
import com.yugo.token.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final InternalApiFilter internalApiFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          InternalApiFilter internalApiFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.internalApiFilter = internalApiFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/api/token/hold/generate").permitAll()  // guarded by InternalApiFilter
                        // Roles mirror the gateway's RoleFilter so direct access is no weaker.
                        .requestMatchers("/api/token", "/api/token/audit-logs",
                                "/api/v1/token/provision/mifare/**").hasAnyRole("ADMIN", "INTERNAL")
                        .requestMatchers("/api/token/revoke", "/api/devices", "/api/devices/**")
                                .hasAnyRole("ADMIN", "OPERATOR", "CONDUCTOR", "DRIVER", "INTERNAL")
                        .requestMatchers("/api/token/**").authenticated()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(internalApiFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
