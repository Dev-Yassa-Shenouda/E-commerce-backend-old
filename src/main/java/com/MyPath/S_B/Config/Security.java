package com.MyPath.S_B.Config;

import com.MyPath.S_B.OAuth2.GithubOAuth2SuccessHandler;
import com.MyPath.S_B.OAuth2.GithubOAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class Security {
    @Autowired
    private BuilderFilter builderFilter;
    @Autowired
    private UserDetails_Service userDetails_Service;
    @Autowired
    private GithubOAuth2UserService githubOAuth2UserService;
    @Autowired
    private PasswordConfig passwordConfig;

    @Autowired
    private GithubOAuth2SuccessHandler githubOAuth2SuccessHandler;


    @Bean
    public AuthenticationManager authentication(HttpSecurity http) {
//        System.out.println("AuthenticationManager: " + SecurityContextHolder.getContext().getAuthentication());
        AuthenticationManagerBuilder a = http.getSharedObject(AuthenticationManagerBuilder.class);
        a.userDetailsService(userDetails_Service).passwordEncoder(passwordConfig.passwordEncoder());
//        System.out.println("AuthenticationManager: " + SecurityContextHolder.getContext().getAuthentication());
        return a.build(); // return the built AuthenticationManager
    }

    @Bean
    public SecurityFilterChain h(HttpSecurity http) {
        System.out.println("SecurityFilterChain: " + SecurityContextHolder.getContext().getAuthentication());
        http
                .cors(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/**").permitAll()
                        .anyRequest().authenticated()
                )
                .sessionManagement(ses -> ses.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .oauth2Login(oauth -> oauth.
                        userInfoEndpoint(userInfo -> userInfo.
                                userService(githubOAuth2UserService))
                        .successHandler(githubOAuth2SuccessHandler)
                )
                .addFilterBefore(builderFilter, UsernamePasswordAuthenticationFilter.class)
//                .authenticationManager(authentication(http))
        ;
        return http.build();
    }

}
