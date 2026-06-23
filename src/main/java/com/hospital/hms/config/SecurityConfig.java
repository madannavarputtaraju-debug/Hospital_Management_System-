package com.hospital.hms.config;

import com.hospital.hms.model.User;
import com.hospital.hms.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/register", "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/doctor/**").hasRole("DOCTOR")
                .requestMatchers("/receptionist/**").hasRole("RECEPTIONIST")
                .requestMatchers("/patient/**").hasRole("PATIENT")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler((request, response, authentication) -> {
                    var roles = authentication.getAuthorities();
                    String redirectUrl = "/";
                    if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) redirectUrl = "/admin/dashboard";
                    else if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR"))) redirectUrl = "/doctor/dashboard";
                    else if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_RECEPTIONIST"))) redirectUrl = "/receptionist/dashboard";
                    else if (roles.stream().anyMatch(a -> a.getAuthority().equals("ROLE_PATIENT"))) redirectUrl = "/patient/dashboard";
                    response.sendRedirect(redirectUrl);
                })
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .csrf(csrf -> csrf.disable());

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return username -> {
            User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
            
            return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Temporarily using NoOp for troubleshooting
        return NoOpPasswordEncoder.getInstance();
    }
}
