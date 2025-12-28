package com.java.springsecurity.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.java.springsecurity.config.JwtFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    			
        return http
        		//CSRF disabled (OK for REST APIs)
        		.csrf(customizer -> customizer.disable()).
        		//Every request requires authentication
                authorizeHttpRequests(request -> request
                		//except these two requ it'll check authentication for all
                		.requestMatchers("/auth/login","/auth/register","/auth/refresh","/refresh")
                		.permitAll()
                		.anyRequest().authenticated()).
                //Auth type = HTTP Basic
                httpBasic(Customizer.withDefaults()).
                //Stateless → no HTTP session stores
                sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                //custom AuthenticationProvider is registered so it'll not use default one
                .authenticationProvider(authenticationProvider())
                //check jwtFilter first then go to nxt filters inSecurity filter chain
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();


    }

//    @Bean
//    public UserDetailsService userDetailsService() {
//
//        UserDetails user1 = User
//                .withDefaultPasswordEncoder()
//                .username("kiran")
//                .password("k@123")
//                .roles("USER")
//                .build();
//
//        UserDetails user2 = User
//                .withDefaultPasswordEncoder()
//                .username("harsh")
//                .password("h@123")
//                .roles("ADMIN")
//                .build();
//        return new InMemoryUserDetailsManager(user1, user2);
//    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
    	//Authentication = username/password
    	DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
    	//Passwords are plain text (NoOp)
        //provider.setPasswordEncoder(NoOpPasswordEncoder.getInstance());
    	//passwords are encrypted
        provider.setPasswordEncoder(new BCryptPasswordEncoder(10));
        //User data comes from your UserDetailsService
        provider.setUserDetailsService(userDetailsService);
        return provider;
    }
    
    
    @Bean
    //get the Authentication manager for authenticating username and password
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
    	return configuration.getAuthenticationManager();
    }
   
}