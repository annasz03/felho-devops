package dev.serviceops.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.core.annotation.Order;
import org.springframework.web.cors.CorsConfiguration;
import java.util.List;

@Configuration
public class SecurityConfig {
    @Value("${app.cors.allowed-origins:http://localhost:4200}")
    private List<String> allowedOrigins;

    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean
    FilterRegistrationBean<JwtFilter> jwtFilterServletRegistration(JwtFilter filter){
        FilterRegistrationBean<JwtFilter> registration=new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }
    @Bean
    @Order(1)
    SecurityFilterChain heartbeatSecurity(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/v1/heartbeats/**")
            .csrf(csrf->csrf.disable())
            .cors(cors->cors.disable())
            .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a->a.anyRequest().permitAll());
        return http.build();
    }
    @Bean
    @Order(2)
    SecurityFilterChain security(HttpSecurity http, JwtFilter jwtFilter) throws Exception {
        http.csrf(csrf->csrf.disable())
            .httpBasic(basic->basic.disable())
            .formLogin(login->login.disable())
            .cors(cors->cors.configurationSource(request->{
                CorsConfiguration c=new CorsConfiguration();
                c.setAllowedOrigins(allowedOrigins);
                c.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
                c.setAllowedHeaders(List.of("*"));
                return c;
            }))
            .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a->a
                .requestMatchers("/api/v1/auth/**","/actuator/health","/actuator/health/**","/actuator/prometheus","/api/v1/heartbeats","/api/v1/heartbeats/**").permitAll()
                .anyRequest().authenticated())
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
