package com.paflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// @Configuration: "이 클래스는 설정 클래스다. 안의 @Bean 메서드가 돌려주는 객체를 Spring에 등록해라"
// 4-3에서 "어떤 주소를 누구에게 열지" 규칙도 이 클래스에 추가합니다.
@Configuration
public class SecurityConfig {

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

}
