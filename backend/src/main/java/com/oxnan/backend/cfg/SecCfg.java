package com.oxnan.backend.cfg;

import com.oxnan.backend.security.JwtFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecCfg
{
    private final JwtFilter Filter;
    private final String AllowedOrigin;

    public SecCfg(
            JwtFilter Filter,
            @Value("${app.cors.allowed-origins}") String AllowedOrigin)
    {
        this.Filter=Filter;
        this.AllowedOrigin=AllowedOrigin;
    }

    @Bean
    public SecurityFilterChain FilterChain(HttpSecurity Http) throws Exception
    {
        return Http
                .cors(Customizer.withDefaults())
                .csrf(Csrf -> Csrf.disable())
                .sessionManagement(Sm -> Sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(Auth -> Auth
                        .requestMatchers(
                                "/api/auth/google",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(Filter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource()
    {
        CorsConfiguration Cfg = new CorsConfiguration();
        Cfg.setAllowedOrigins(List.of(AllowedOrigin));
        Cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        Cfg.setAllowedHeaders(List.of("*"));
        Cfg.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource Src = new UrlBasedCorsConfigurationSource();
        Src.registerCorsConfiguration("/**", Cfg);
        return Src;
    }
}