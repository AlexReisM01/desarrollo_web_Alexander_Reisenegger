package cl.aves.observaciones.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SeguridadConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        var administrador = User.withUsername("cc5002")
                .password(passwordEncoder.encode("examen2026-2"))
                .roles("ADMIN", "AUDITOR")
                .build();
        var auditor = User.withUsername("auditor")
                .password(passwordEncoder.encode("log-auditor"))
                .roles("AUDITOR")
                .build();
        return new InMemoryUserDetailsManager(administrador, auditor);
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(authorization -> authorization
                .requestMatchers("/admin-registros", "/admin-registros/**").hasRole("ADMIN")
                .requestMatchers("/mensajes-log", "/mensajes-log/**").hasRole("AUDITOR")
                .anyRequest().permitAll());
        http.formLogin(Customizer.withDefaults());
        http.logout(Customizer.withDefaults());
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));
        return http.build();
    }
}