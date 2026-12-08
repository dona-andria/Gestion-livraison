package com.sio2.livraison.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, TokenService tokens) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .httpBasic(b -> b.disable())
            .formLogin(f -> f.disable())
            .authorizeHttpRequests(a -> a
                .requestMatchers("/error").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/inscription").permitAll()
                .requestMatchers("/api/auth/**").authenticated()
                .requestMatchers("/api/utilisateurs/clients").hasAnyRole("ADMIN", "DISPATCHER")
                .requestMatchers("/api/utilisateurs/**").hasRole("ADMIN")
                .requestMatchers("/api/livreurs/**").hasAnyRole("ADMIN", "DISPATCHER")
                .requestMatchers("/api/dashboard").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/commandes", "/api/commandes/*").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/commandes/*/statut").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/commandes/*/assigner").hasAnyRole("ADMIN", "DISPATCHER")
                .requestMatchers(HttpMethod.POST, "/api/commandes").hasAnyRole("ADMIN", "DISPATCHER", "CLIENT")
                .requestMatchers(HttpMethod.PUT, "/api/commandes/*").hasAnyRole("ADMIN", "DISPATCHER", "CLIENT")
                .requestMatchers(HttpMethod.DELETE, "/api/commandes/*").hasRole("ADMIN")
                .anyRequest().denyAll())
            .exceptionHandling(e -> e
                .authenticationEntryPoint((req, res, ex) ->
                        ecrire(res, HttpServletResponse.SC_UNAUTHORIZED, "Authentification requise ou session expirée."))
                .accessDeniedHandler((req, res, ex) ->
                        ecrire(res, HttpServletResponse.SC_FORBIDDEN, "Accès refusé pour votre rôle.")))
            .addFilterBefore(new TokenAuthFilter(tokens), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private static void ecrire(HttpServletResponse res, int status, String message) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
