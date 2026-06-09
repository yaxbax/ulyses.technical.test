package com.septeo.ulyses.technical.test.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Application security configuration.
 *
 * <p>Access rules (see the assignment):
 * <ul>
 *   <li>All <b>GET</b> endpoints are public (no authentication required).</li>
 *   <li>All <b>POST / PUT / DELETE</b> endpoints require authentication
 *       <i>and</i> authorization (role {@code ADMIN}).</li>
 * </ul>
 *
 * <p>Authentication: HTTP Basic, with users declared in memory
 * ({@link InMemoryUserDetailsManager}) and BCrypt-hashed passwords.
 * The API is <b>stateless</b>: no HTTP session is ever created.
 */
@Configuration
public class SecurityConfig {

    /**
     * Administrator credentials, externalized in the configuration
     * (default values are provided for an immediate local startup).
     * In production these values would come from environment variables.
     */
    @Value("${app.security.admin.username:admin}")
    private String adminUsername;

    @Value("${app.security.admin.password:admin123}")
    private String adminPassword;

    /**
     * Password encoder: BCrypt.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * In-memory user store.
     * A single administrator account is declared, which is enough to protect writes.
     */
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails admin = User.withUsername(adminUsername)
                .password(passwordEncoder.encode(adminPassword))
                .roles(Role.ADMIN.name())
                .build();

        return new InMemoryUserDetailsManager(admin);
    }

    /**
     * Security filter chain: defines the authorization rules per HTTP method.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PathRequest.toH2Console()).permitAll()
                        .requestMatchers(HttpMethod.GET, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/**").hasRole(Role.ADMIN.name())
                        .requestMatchers(HttpMethod.PUT, "/**").hasRole(Role.ADMIN.name())
                        .requestMatchers(HttpMethod.DELETE, "/**").hasRole(Role.ADMIN.name())
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }
}
