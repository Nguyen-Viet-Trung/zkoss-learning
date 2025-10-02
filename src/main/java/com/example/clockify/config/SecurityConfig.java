package com.example.clockify.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf().ignoringAntMatchers("/zkau", "/zkau/**")
                .and()
                .authorizeRequests()
                .antMatchers("/zkau", "/zkau/**", "/css/**", "/js/**", "/images/**").permitAll()
                .antMatchers("/clockify/user.zul", "/clockify/project.zul", "/clockify/admin_time_entries.zul").hasRole("ADMIN")
                .antMatchers("/clockify/**", "/index.zul").authenticated()
                .antMatchers("/login.zul", "/login").not().fullyAuthenticated()
                .anyRequest().permitAll()
                .and()
                .formLogin()
                .loginPage("/login.zul")
                .successHandler((request, response, authentication) -> {
                    // Nếu login thành công thì luôn redirect sang index
                    response.sendRedirect("/index.zul");
                })
                .permitAll()
                .and()
                .logout().permitAll()
                .and()
                .exceptionHandling().accessDeniedHandler(accessDeniedHandler());

        return http.build();
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        AccessDeniedHandlerImpl handler = new AccessDeniedHandlerImpl();
        handler.setErrorPage("/403.zul"); // điều hướng đến 403.zul
        return handler;
    }
}
