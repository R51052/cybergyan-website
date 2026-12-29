
package com.cybergyan.config;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.cybergyan.service.CustomUserDetailsService;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    @Value("${app.cors.allowed-origins:http://localhost:5500,http://127.0.0.1:5500,http://127.0.0.1:5501}")
    private String allowedOrigins;

    public SecurityConfig(
            CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }

    // 1. Password encryption
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 2. Authentication provider
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(customUserDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    // 3. Authentication manager
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    // 4. Security context repository
    // This bean is also injected into AdminController
    @Bean
    public SecurityContextRepository securityContextRepository() {

        return new HttpSessionSecurityContextRepository();
    }

    // 5. CSRF token repository
    @Bean
    public CsrfTokenRepository csrfTokenRepository() {

        HttpSessionCsrfTokenRepository repository =
                new HttpSessionCsrfTokenRepository();

        repository.setHeaderName("X-CSRF-TOKEN");

        return repository;
    }

    // 6. CORS configuration
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                Arrays.asList(allowedOrigins.split(","))
        );

        configuration.setAllowedMethods(
                Arrays.asList(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
        );

        configuration.setAllowedHeaders(
                Arrays.asList(
                        "Content-Type",
                        "Accept",
                        "X-CSRF-TOKEN"
                )
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    // 7. Main security configuration
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .cors(cors -> cors.configurationSource(
                    corsConfigurationSource()
            ))

            .csrf(csrf -> csrf
                    .csrfTokenRepository(csrfTokenRepository())
                    .ignoringRequestMatchers(
                            "/api/contact",
                            "/api/membership"
                    )
            )

            .securityContext(context -> context
                    .securityContextRepository(
                            securityContextRepository()
                    )
            )

            .authenticationProvider(authenticationProvider())

            .authorizeHttpRequests(auth -> auth

                    // Allow CORS preflight requests
                    .requestMatchers(HttpMethod.OPTIONS, "/**")
                    .permitAll()

                    // Public POST APIs
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/contact",
                            "/api/membership"
                    ).permitAll()

                    // Public GET APIs
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/membership/count",
                            "/api/events",
                            "/api/events/featured",
                            "/api/team-members",
                            "/api/team-members/type/**"
                    ).permitAll()

                    // Public event uploads
                    .requestMatchers(
                            HttpMethod.GET,
                            "/uploads/events/**"
                    ).permitAll()

                    // Admin login and CSRF endpoints
                    .requestMatchers(
                            "/api/admin/csrf",
                            "/api/admin/login"
                    ).permitAll()

                    // All team-member admin APIs
                    .requestMatchers(
                            "/api/team-members/admin/**"
                    ).hasRole("ADMIN")

                    // All other admin APIs
                    .requestMatchers(
                            "/api/admin/**"
                    ).hasRole("ADMIN")

                    // Contact and membership admin access
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/contact",
                            "/api/contact/**",
                            "/api/membership",
                            "/api/membership/**"
                    ).hasRole("ADMIN")

                    // Everything else requires authentication
                    .anyRequest().authenticated()
            )

            // Custom authentication error response
            .exceptionHandling(exception -> exception

                    .authenticationEntryPoint(
                            (request, response, authException) -> {

                        response.setStatus(
                                HttpServletResponse.SC_UNAUTHORIZED
                        );

                        response.setContentType(
                                MediaType.APPLICATION_JSON_VALUE
                        );

                        response.getWriter().write(
                                "{\"error\":\"Authentication required. Please log in as an administrator.\"}"
                        );
                    })

                    .accessDeniedHandler(
                            (request, response, accessDeniedException) -> {

                        response.setStatus(
                                HttpServletResponse.SC_FORBIDDEN
                        );

                        response.setContentType(
                                MediaType.APPLICATION_JSON_VALUE
                        );

                        response.getWriter().write(
                                "{\"error\":\"Access denied. You do not have permission to access this resource.\"}"
                        );
                    })
            )

            // Disable default authentication mechanisms
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            .logout(logout -> logout.disable());

        return http.build();
    }
}

