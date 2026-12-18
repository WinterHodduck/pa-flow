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

// @Configuration: "이 클래스는 설정 클래스다. 안의 @Bean 메서드가 돌려주는 객체를 Spring에 등록해라"
// 4-3에서 "어떤 주소를 누구에게 열지" 규칙도 이 클래스에 추가합니다.
@Configuration
public class SecurityConfig {

    // ===== ① 필터의 예외를 GlobalExceptionHandler로 넘겨줄 "다리" =====
    // HandlerExceptionResolver: Spring MVC가 예외를 받아 알맞은 @ExceptionHandler를 찾아 주는 담당자
    // @Qualifier("handlerExceptionResolver"):
    // 이 타입의 Bean이 Spring 안에 여러 개 있어서, "그중 이 이름의 Bean을 달라"고 콕 집어 주는 표시
    // (이름 없이 타입만으로 받으면 Spring이 어느 걸 넣을지 몰라서 서버 시작 시 오류)
    private final HandlerExceptionResolver handlerExceptionResolver;

    public SecurityConfig(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver handlerExceptionResolver) {
        this.handlerExceptionResolver = handlerExceptionResolver;
    }

    // @Bean: 이 메서드가 돌려주는 객체를 Spring이 관리하는 Bean으로 등록
    // BCryptPasswordEncoder는 Spring Security가 만든 클래스라 우리가 @Component를 붙일 수 없음
    // → 대신 여기서 직접 new 해서 등록
    //
    // PasswordEncoder 타입의 Bean이 하나 있으면, Spring Security는 로그인할 때 자동으로 이걸 써서
    // matches(입력한 비밀번호, DB의 해시)로 비밀번호가 맞는지 확인합니다.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ===== 필터 체인 규칙: "어떤 요청을 누구에게 열고, 어떻게 응답할지" =====
    // 4-1에서는 이 Bean이 없어서 Spring Security가 기본 규칙(전부 잠금 + 로그인 화면 + Basic)을 썼습니다.
    // 이 Bean을 만들면 기본 규칙 대신 여기 적은 규칙을 씁니다.
    //
    // HttpSecurity: 규칙을 하나씩 조립하는 도구. 각 메서드에 람다로 세부 설정을 넘깁니다.
    // (3-2의 ResponseEntity.status(...).body(...) 같은 빌더 방식)
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.spa())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                // ===== ② 주소별 접근 규칙: 위에서부터 차례로, 처음 맞는 규칙 하나만 적용 =====
                // 좁은 규칙(특정 주소)을 위에, 넓은 규칙(anyRequest)을 맨 아래에
                .authorizeHttpRequests(auth -> auth
                        // 누구나: 로그인 API, 오류 응답 주소
                        .requestMatchers("/api/auth/login", "/error").permitAll()
                        // 관리자만: /api/admin 아래의 모든 주소 (**)
                        // hasRole("ADMIN") → Spring이 ROLE_을 붙여 "ROLE_ADMIN" 권한이 있는지 확인
                        // CustomUserDetails.getAuthorities()가 돌려준 권한 목록을 봄 (4-2)
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // 나머지: 로그인한 사람이면 누구나
                        .anyRequest().authenticated())

                // ===== ③ 필터에서 막혔을 때: 직접 응답하지 않고 GlobalExceptionHandler로 넘김 =====
                .exceptionHandling(ex -> ex
                        // 로그인 안 한 사람이 막힌 주소에 오면 (→ 401)
                        // 람다의 매개변수 3개: 요청, 응답, 발생한 예외
                        // resolveException(요청, 응답, 처리할Controller(없으니 null), 예외)
                        .authenticationEntryPoint((request, response, authException) -> handlerExceptionResolver
                                .resolveException(request, response, null, authException))
                        // 로그인은 했지만 권한이 없거나, CSRF 토큰이 틀리면 (→ 403)
                        .accessDeniedHandler((request, response, accessDeniedException) -> handlerExceptionResolver
                                .resolveException(request, response, null, accessDeniedException)))

                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT))
                        .deleteCookies("JSESSIONID"));

        return http.build();
    }

    // ===== 로그인 담당자 =====
    // AuthenticationManager: "이 이메일·비밀번호가 맞는지 확인해 줘"를 처리하는 객체.
    // 4-2에서 등록한 UserDetailsService와 PasswordEncoder를 Spring이 알아서 연결해서 만들어 둠.
    // 우리 Controller에서 쓰려면 Bean으로 꺼내 둬야 해서 이 메서드를 만듦
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // ===== 로그인 정보를 세션에 저장하는 도구 =====
    // 로그인 성공 결과를 세션(HttpSession)에 넣어 두면, 다음 요청 때 필터가 세션에서 꺼내 "로그인한 사람"으로 인식함
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

}
