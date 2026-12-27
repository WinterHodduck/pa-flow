package com.paflow.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.servlet.HandlerExceptionResolver;

/*
 * [폴더] config : 앱 전체에 적용되는 설정
 * [역할] 보안 규칙을 한 곳에서 정함: 누가 어떤 주소에 들어올 수 있나, 로그아웃은 어떻게 하나
 */
@Configuration
public class SecurityConfig {

    private final HandlerExceptionResolver handlerExceptionResolver;

    // [역할] 필요한 부품을 스프링이 넣어 주는 생성자 (생성자 주입)
    public SecurityConfig(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver handlerExceptionResolver) {
        this.handlerExceptionResolver = handlerExceptionResolver;
    }

    // [역할] 비밀번호를 암호화하고 비교하는 도구를 준비함 (BCrypt)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // [역할] 모든 요청이 Controller에 닿기 전에 거치는 검사 규칙: CSRF, 로그인 여부, 관리자 권한, 로그아웃
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.spa())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers("/api/auth/login", "/error").permitAll()

                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        .anyRequest().authenticated())

                .exceptionHandling(ex -> ex

                        .authenticationEntryPoint((request, response, authException) -> handlerExceptionResolver
                                .resolveException(request, response, null, authException))

                        .accessDeniedHandler((request, response, accessDeniedException) -> handlerExceptionResolver
                                .resolveException(request, response, null, accessDeniedException)))

                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT))
                        .deleteCookies("JSESSIONID"));

        return http.build();
    }

    // [역할] 이메일과 비밀번호가 맞는지 확인하는 담당자를 준비함. AuthController가 사용
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // [역할] 로그인 정보를 세션에 저장하는 도구를 준비함
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

}
