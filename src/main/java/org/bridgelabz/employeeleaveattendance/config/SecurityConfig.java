package org.bridgelabz.employeeleaveattendance.config;

import org.bridgelabz.employeeleaveattendance.exception.EmployeeNotFoundException;
import org.bridgelabz.employeeleaveattendance.model.Employee;
import org.bridgelabz.employeeleaveattendance.repositories.EmployeeRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    private final EmployeeRepository employeeRepository;

    public SecurityConfig(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/error",
                                "/oauth2/**",
                                "/login/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )

                .oauth2Login(oauth -> oauth
                        .userInfoEndpoint(userInfo -> userInfo
                                .oidcUserService(oidcUserService())
                        )
                );

        return http.build();
    }

    @Bean
    public OidcUserService oidcUserService() {

        return new OidcUserService() {

            @Override
            public OidcUser loadUser(
                    OidcUserRequest userRequest) {

                OidcUser oidcUser =
                        super.loadUser(userRequest);

                String email = oidcUser.getEmail();

                System.out.println(
                        "Google User ID: "
                                + oidcUser.getSubject()
                );

                System.out.println(
                        "Google Email: "
                                + email
                );

                System.out.println(
                        "Google Name: "
                                + oidcUser.getFullName()
                );

                // Find employee using Google email
                Employee employee = employeeRepository
                        .findByEmail(email)
                        .orElseThrow(() ->
                                new EmployeeNotFoundException(
                                        "No employee found with Google email: "
                                                + email
                                ));

                System.out.println(
                        "Employee ID: "
                                + employee.getId()
                );

                System.out.println(
                        "Employee Role: "
                                + employee.getRole()
                );

                return oidcUser;
            }
        };
    }
}