package com.example.LearnJWT.config;

import java.io.IOException;
//import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
//import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.LearnJWT.service.JwtService;
import com.example.LearnJWT.service.MyUserDetailService;
import com.fasterxml.jackson.databind.ObjectMapper;
//import org.springframework.boot.web.servlet.FilterRegistrationBean; 
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
	
	@Autowired
	JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private MyUserDetailService userDetailService;

    @Autowired
    private JwtService jwtService;
    
   // @Autowired
    //private IpRestrictionFilter ipRestrictionFilter; // Inject IP restriction filter

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(registry -> {
                    registry.requestMatchers("/home", "/register/**", "/authenticate","/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll();
                    registry.requestMatchers("/admin/**").hasRole("ADMIN");
                    registry.requestMatchers("/user/**").hasRole("USER");
                    registry.requestMatchers("/h2-console/**").permitAll();// for h2 db access permission
                    registry.anyRequest().authenticated();
                })
                .httpBasic(AbstractHttpConfigurer::disable)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
    
    // Ip RestrictionFilter validation
//    @Bean
//    public FilterRegistrationBean<IpRestrictionFilter> ipRestrictionFilterRegistrationBean(IpRestrictionFilter ipRestrictionFilter) {
//        FilterRegistrationBean<IpRestrictionFilter> registrationBean = new FilterRegistrationBean<>();
//        registrationBean.setFilter(ipRestrictionFilter);
//        registrationBean.addUrlPatterns("/*"); // Or specific URL patterns
//        registrationBean.setOrder(1); // Ensure it runs after the authorization filter
//        return registrationBean;
//    }

    
    
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return new AuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                    Authentication authentication) throws IOException, ServletException {
                org.springframework.security.core.userdetails.User user = (org.springframework.security.core.userdetails.User) authentication.getPrincipal();

                String jwtToken = jwtService.generateToken(user);

                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                new ObjectMapper().writeValue(response.getOutputStream(), jwtToken);
            }
        };
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return userDetailService;
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailService);
        provider.setPasswordEncoder(passwordEncoder()); // Important: Set the password encoder
        return provider;
    }

//    @Bean
//    public AuthenticationManager authenticationManager() {
//        return new ProviderManager(List.of(authenticationProvider()));
//    }
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}