package com.seha.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.accept.ContentNegotiationStrategy;
import org.springframework.web.accept.HeaderContentNegotiationStrategy;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;

@Configuration
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        //protect endpoints
        http.authorizeHttpRequests(requests -> requests
                .requestMatchers("/api/orders/**").authenticated() //secure orders path
                .anyRequest().permitAll() // keep other endpoints public for guests
        );

        //configure OAuth2 Resource Server using the lambda DSL
        http.oauth2ResourceServer(oauth2 -> oauth2
                .jwt(Customizer.withDefaults()) //turn on automatic JWT validation
        );

        //force a non-empty friendly response body for 401 unauthorized response
        http.exceptionHandling(exception -> exception
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);

                    // You can customize this JSON string to say whatever you want!
                    String jsonBody = "{"
                            + "\"status\": 401,"
                            + "\"error\": \"Unauthorized\","
                            + "\"message\": \"Secure session required. Please sign in to access your order history.\""
                            + "}";

                    response.getWriter().write(jsonBody);
                })
        );

        //enable CORS handling so angular frontend can communicate
        http.cors(Customizer.withDefaults());

        //add content negotiation strategy
        http.setSharedObject(ContentNegotiationStrategy.class, new HeaderContentNegotiationStrategy());

        //disable CSRF since JWTs protect against CSRF vulnerabilities automatically
        http.csrf(AbstractHttpConfigurer::disable);


        return http.build();
    }
}