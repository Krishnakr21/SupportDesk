package com.supportdesk.ticketsystem.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity(prePostEnabled = true)   // Enables @PreAuthorize
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedOriginPattern("*");
        config.addAllowedHeader("*");
        config.addAllowedMethod("*"); // GET, POST, PUT, PATCH, DELETE

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                // Disable CSRF + CORS for stateless REST API
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))


                // No session should be created — JWT based
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // ROUTE-BASED ACCESS CONTROL
                .authorizeHttpRequests(auth -> auth

                        // ================= FRONTEND =================
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/login.html",
                                "/dashboard.html",
                                "/tickets.html",
                                "/ticket-view.html",
                                "/create-ticket.html",
                                "/admin-categories.html",
                                "/admin-priorities.html",
                                "/register.html",
                                "/admin-create-agent.html",
                                "/admin-create-customer.html",
                                "/admin-users.html",
                                "/ticket-history.html",
                                "/ticket-history-detail.html",

                                "/css/**",
                                "/js/**",
                                "/assets/**",
                                "/layout/**",
                                "/uploads/**"
                                ).permitAll()

                        // ================= AUTH =================
                        .requestMatchers("/api/auth/**").permitAll()

                        // ================= LOOKUP APIs =================
                        .requestMatchers(
                                "/api/categories/**",
                                "/api/priorities/**"
                        ).authenticated()

                        // ================= ADMIN =================
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // ================= AGENT =================
                        .requestMatchers("/api/agent/**").hasAnyRole("ADMIN", "AGENT")

                        // ================= CUSTOMER =================
                        .requestMatchers("/api/customer/**").hasRole("CUSTOMER")

                        // ================= TICKETS =================
                        .requestMatchers("/api/tickets/**").authenticated()

                        .anyRequest().authenticated()
                )

                // Disable default login pages
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable());

        // JWT FILTER before Spring Security Authentication Filter
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
